package tbricks.escrow.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import openmrkt.enclib.utility.UniqueKeyGenerator;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.BodyInserters;
import reactor.core.publisher.Mono;
import tbricks.escrow.beans.MpesaWebClientBean;
import tbricks.escrow.beans.ThreadExecuterBean;
import tbricks.escrow.constants.ConfigConstants;
import tbricks.escrow.constants.HttpMessageConstants;
import tbricks.escrow.constants.MpesaEndpointsConstants;
import tbricks.escrow.dto.req.PaymentInitReq;
import tbricks.escrow.dto.req.PaymentReq;
import tbricks.escrow.dto.res.MpesaResponse;
import tbricks.escrow.dto.res.PaymentInitResponse;
import tbricks.escrow.enums.PaymentType;
import tbricks.escrow.models.Merchant;
import tbricks.escrow.models.PaymentOrder;
import tbricks.escrow.repository.PaymentOrderRepository;
import tbricks.escrow.utility.CustomJsonResponse;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Slf4j
@Service
public class PaymentService {
  @Autowired
  private MpesaAuthService authService;
  @Autowired
  private MpesaWebClientBean mpesaClient;
  @Autowired
  private RabbitMqSenderService mqSenderService;
  @Autowired
  private PaymentOrderRepository paymentOrderRepository;
  @Autowired
  private RedisTemplate<String,String> redisTemplate;
  @Autowired
  private ObjectMapper objectMapper;
  @Autowired
  private ThreadExecuterBean threadExecuterBean;

  @Value("${mpesa.businessShortCode}")
  private String businessShortCode;

  public ResponseEntity<CustomJsonResponse<PaymentInitResponse>> initiatePayment(PaymentInitReq req){
      Merchant merchant  = (Merchant) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

      String phone =  req.getPhone();
     if(phone.length() < 9){
       return ResponseEntity.status(HttpStatus.BAD_REQUEST)
               .body(CustomJsonResponse.error(HttpMessageConstants.INVALID_PHONE_FORMAT));
     }

     String mobile =  phone.substring(phone.length() -9);
     String reqId =  UniqueKeyGenerator.generateUniqueKey().toUpperCase();
    PaymentReq paymentReq =  new PaymentReq();
     paymentReq.setAmount(req.getAmount());
     paymentReq.setPhone(mobile);
     paymentReq.setCheckoutId(reqId);
     paymentReq.setOrderId(req.getOrderId());
     paymentReq.setMerchant(merchant);

     mqSenderService.sendStkPushInitRequest(paymentReq);
     PaymentInitResponse response =  new PaymentInitResponse();
     response.setRequestId(reqId);

     return ResponseEntity.status(HttpStatus.OK)
             .body(CustomJsonResponse.success(HttpMessageConstants.SUCCESS,response));
  }

  @RabbitListener(queues = "stkPushInitQueue")
  public void triggerMpesaStkPush(PaymentReq stk) {
      Merchant merchant =  stk.getMerchant();
    DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    var timestamp = LocalDateTime.now().format(format);
    ObjectNode req = JsonNodeFactory.instance.objectNode();
    var password = this.authService.getMpesaMerchantPassword(timestamp);
    req.put("BusinessShortCode",businessShortCode);
    req.put("Password", password);
    req.put("Timestamp", timestamp);
    req.put("TransactionType", "CustomerPayBillOnline");
    req.put("Amount", Long.valueOf(stk.getAmount()));
    req.put("PartyA", "600986");
    req.put("PartyB", "600000");
    req.put("PhoneNumber", "254" + stk.getPhone());
    req.put("CallBackURL", "https://wintradein.com/konnect-wifi/payment/result");
    req.put("AccountReference", merchant.getBusinessName());
    req.put("TransactionDesc", merchant.getBusinessName()+ " : (" + stk.getPhone() + ")");

    log.info("request info {}",req);

    String access_token =  this.authService.getMpesaAccessToken();
    log.info("access token {}",access_token);
    Mono<String> responseMono = this.mpesaClient.webClient.post().uri(MpesaEndpointsConstants.STK_PUSH)
            .header("Authorization", "Bearer " + access_token)
            .contentType(MediaType.APPLICATION_JSON).body(BodyInserters.fromValue(req))
            .accept(MediaType.APPLICATION_JSON).retrieve().bodyToMono(String.class)
            .doOnSubscribe(subscription -> {
                log.debug("Making M-Pesa request to: {}", MpesaEndpointsConstants.STK_PUSH);
                log.debug("Request body: {}", req);
            })
            .doOnSuccess(response -> {
                log.debug("M-Pesa response: {}", response);
            })
            .doOnError(error -> {
                log.error("M-Pesa request failed. URL: {}, Body: {}, Error: {}",
                        MpesaEndpointsConstants.STK_PUSH, req, error.getMessage(), error);
            });

    try {
      String responseJson = responseMono.block();
      if (responseJson != null) {

        // Deserialize JSON into MpesaResponse object
        MpesaResponse response = objectMapper.readValue(responseJson, MpesaResponse.class);

        PaymentOrder paymentOrder =  new PaymentOrder();
        paymentOrder.setCheckoutId(response.getCheckoutRequestID());
        paymentOrder.setOrderId(stk.getOrderId());
        paymentOrder.setAmount(stk.getAmount());
        paymentOrder.setRequestId(stk.getRequestId());
        paymentOrder.setCompleted(false);
        paymentOrder.setPaymentType(PaymentType.MPESA);
       PaymentOrder savedPayment =  paymentOrderRepository.save(paymentOrder);

        //cache the same transaction record in redis for optimal polling by merchant
        try{
          String paymentStr =  objectMapper.writeValueAsString(savedPayment);
          redisTemplate.opsForValue().set(ConfigConstants.REDIS_PAY_CACHE_PREFIX+stk.getRequestId(),paymentStr, Duration.ofMinutes(45));
          log.info("Payment record set to cache {}",savedPayment.getCheckoutId());
        }catch (JsonProcessingException e){
          log.error("Error setting payment to redis cache {}",e.getMessage());
        }

      }

    } catch (Exception ex) {
      log.error("Error making stk push ,merchant: {}, phone: {},{}",merchant.getId(),stk.getPhone(),ex.getMessage());
    }

  }


  @Transactional
  @RabbitListener(queues = "checkOutIdConfirmationQueue")
  public void checkoutIdConfirmation(PaymentReq paymentReq){
      threadExecuterBean.addTask(new Runnable() {
          @Override
          public void run() {
              try{
                  Thread.sleep(2000);
                  MpesaResponse results =  getTxStatusByCheckoutRequestId(paymentReq.getCheckoutId());
                  saveOrUpdatePaymentMessage(results.toString(),paymentReq.getCheckoutId());
                  log.info("polling checkoutId {}",paymentReq.getCheckoutId());
                  log.info("checkoutId {}, results: {}",paymentReq.getCheckoutId(),results);
              }catch (Exception e){
                  log.error("Error polling checkoutId: {}",e.getMessage());
              }
          }
      });

  }

    @Transactional
    private void saveOrUpdatePaymentMessage(String message, String requestId) {
        // Check if a payment with the same requestId exists
        Optional<PaymentOrder> existingPayment = paymentOrderRepository.findByRequestId(requestId);

        // If it exists, update the payment (you can modify the payment fields as
        // needed)
        existingPayment.ifPresent(existing -> {
            existing.setCompleted(true);
            paymentOrderRepository.save(existing);
        });

    }

    public MpesaResponse getTxStatusByCheckoutRequestId(String checkoutRequestId) {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        var timestamp = LocalDateTime.now().format(format);
        ObjectNode body = JsonNodeFactory.instance.objectNode();
        body.put("BusinessShortCode", businessShortCode);
        body.put("Password", this.authService.getMpesaMerchantPassword(timestamp));
        body.put("Timestamp", timestamp);
        body.put("CheckoutRequestID", checkoutRequestId);

        Mono<String> responseMono = this.mpesaClient.webClient.post().uri(MpesaEndpointsConstants.TX_QUERY)
                .header("Authorization", "Bearer " + this.authService.getMpesaAccessToken())
                .contentType(MediaType.APPLICATION_JSON).body(BodyInserters.fromValue(body))
                .accept(MediaType.APPLICATION_JSON).retrieve()
                .bodyToMono(String.class);

        try {
            String responseJson = responseMono.block();
            if (responseJson != null) {
                return new Gson().fromJson(responseJson, MpesaResponse.class);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            ObjectNode node = JsonNodeFactory.instance.objectNode();
            node.put("success", false);
            node.put("message", "An error ocurred");
            return null;

        }

        return null;
    }

}
