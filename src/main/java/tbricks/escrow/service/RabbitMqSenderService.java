package tbricks.escrow.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tbricks.escrow.dto.req.PaymentReq;

@Slf4j
@Service
public class RabbitMqSenderService {
    @Autowired
    private ObjectMapper objectMapper;

    private final RabbitTemplate rabbitTemplate;


    public RabbitMqSenderService(RabbitTemplate rabbitTemplate) {

        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendStkPushInitRequest(PaymentReq req){

//            String json  = objectMapper.writeValueAsString(req);
            rabbitTemplate.convertAndSend("stkPushExchange","stkPush.init",req);
//        } catch (JsonProcessingException e) {
//            log.error("Failed to convert to json {}",e.getMessage());
//        }

    }

    public void sendMpesaCheckoutRequestId(PaymentReq paymentRequest) {
        rabbitTemplate.convertAndSend("stkPushExchange", "transaction.confirm", paymentRequest);
        return ;
    }
}
