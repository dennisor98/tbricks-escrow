package tbricks.escrow.service;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import openmrkt.enclib.utility.UniqueKeyGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import tbricks.escrow.constants.ConfigConstants;
import tbricks.escrow.constants.HttpMessageConstants;
import tbricks.escrow.dto.RedisOtpValue;
import tbricks.escrow.dto.req.GetOTPReqDto;
import tbricks.escrow.dto.req.VerifyOTPDto;
import tbricks.escrow.dto.res.GetOtpResponse;
import tbricks.escrow.dto.res.MerchantAuthDetailsRes;
import tbricks.escrow.dto.res.VerifyOtpResponse;
import tbricks.escrow.models.Merchant;
import tbricks.escrow.repository.MerchantRepository;
import tbricks.escrow.utility.CustomJsonResponse;
import tbricks.jwtauth.interfaces.UserDetailsAdapter;
import tbricks.jwtauth.service.JwtService;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
public class AuthService {
   @Autowired
    private MerchantRepository merchantRepository;
   @Autowired
   private RedisTemplate<String,String> redisTemplate;
   @Autowired
   private ObjectMapper objectMapper;
   @Autowired
   private Gson gson;
   @Autowired
   private JwtService jwtService;

   public ResponseEntity<CustomJsonResponse<GetOtpResponse>> getOTP(@Valid GetOTPReqDto req) throws JsonProcessingException {
       String mobileStr =  req.getMobileNumber();
       if(mobileStr.length() < 9){
           return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                   .body(CustomJsonResponse.error(HttpMessageConstants.INVALID_PHONE_FORMAT));
       }

       String mobileNumber = mobileStr.substring(mobileStr.length() -9);
       Optional<Merchant> merchantOptional = merchantRepository.findMerchantByPrimaryMobileNumber(mobileNumber);

       if(merchantOptional.isEmpty()){
           return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                   .body(CustomJsonResponse.error(HttpMessageConstants.MERCHANT_NOT_FOUND));
       }
       Merchant merchant =  merchantOptional.get();
       String code = UniqueKeyGenerator.generateOTP(4);
       String hash = UniqueKeyGenerator.generateOTPHash();

       RedisOtpValue value =  new RedisOtpValue();
       value.setCode(code);
       value.setMerchant(merchant);

       String valueStr =  objectMapper.writeValueAsString(value);


       try{
           //cache the otp information in redis for 5 minutes
           redisTemplate.opsForValue().set(ConfigConstants.REDIS_OTP_PREFIX +hash,valueStr, Duration.ofMinutes(5));
           //call the sms sender service here
           log.info("code : {}",code);
           log.info("OTP cached and sent {}",mobileStr);

           GetOtpResponse response =  new GetOtpResponse();
           response.setHash(hash);
           return ResponseEntity.status(HttpStatus.OK)
                   .body(CustomJsonResponse.success("OTP sent to your phone number",response));
       }catch (Exception e){
           log.error("OTP send failed {} {}",mobileStr,e.getMessage());

           return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                   .body(CustomJsonResponse.error(HttpMessageConstants.SERVER_ERROR));
       }
   }

  public ResponseEntity<CustomJsonResponse<VerifyOtpResponse>> verifyOTP(@Valid VerifyOTPDto req){
       String otpStr = redisTemplate.opsForValue().get(ConfigConstants.REDIS_OTP_PREFIX+req.getHash());

       if(otpStr == null){
          return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                  .body(CustomJsonResponse.error(HttpMessageConstants.OTP_EXPIRED_OR_NOT_REQUESTED));
       }
       RedisOtpValue cacheValue  =  gson.fromJson(otpStr,RedisOtpValue.class);
       String code =  cacheValue.getCode();
       if(!code.equalsIgnoreCase(req.getCode())){
           return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                   .body(CustomJsonResponse.error(HttpMessageConstants.INVALID_OTP_CODE));
       }
       Merchant merchant = cacheValue.getMerchant();

      UserDetailsAdapter<Merchant> userDetailsAdapter =  new UserDetailsAdapterImpl();
       String accessToken =  jwtService.generateToken(merchant,userDetailsAdapter);
       String refresh_token =  jwtService.generateRefreshToken(merchant,userDetailsAdapter);

      VerifyOtpResponse response = new VerifyOtpResponse();
      response.setAccess_token(accessToken);
      response.setMerchantId(merchant.getId());
      response.setBusinessName(merchant.getBusinessName());
      response.setRefresh_token(refresh_token);
       return  ResponseEntity.status(HttpStatus.OK)
               .body(CustomJsonResponse.success(HttpMessageConstants.SUCCESS,response));
  }

public ResponseEntity<CustomJsonResponse<MerchantAuthDetailsRes>> getMerchantAuthDetails(){
    Merchant merchant = (Merchant) Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getPrincipal();
    MerchantAuthDetailsRes res =  new MerchantAuthDetailsRes();
    assert merchant != null;
    res.setApiKey(merchant.getMerchantKey());
    res.setApiSecret(merchant.getMerchantSecret());

    return ResponseEntity.status(HttpStatus.OK)
            .body(CustomJsonResponse.success(HttpMessageConstants.SUCCESS,res));
}

public ResponseEntity<CustomJsonResponse<MerchantAuthDetailsRes>> regenerateMerchantAuthKeys(){
    Merchant merchant = (Merchant) Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getPrincipal();
    merchant.setMerchantKey(UniqueKeyGenerator.generateUniqueKey(10));
    merchant.setMerchantSecret(UniqueKeyGenerator.generateUniqueKey(32));
    try{
    Merchant savedMerchant =   merchantRepository.save(merchant);
        log.info("Merchant auth keys regenerate success {}",merchant.getId());
        MerchantAuthDetailsRes res =  new MerchantAuthDetailsRes();
        res.setApiKey(savedMerchant.getMerchantKey());
        res.setApiSecret(savedMerchant.getMerchantSecret());
        return ResponseEntity.status(HttpStatus.OK)
                .body(CustomJsonResponse.success(HttpMessageConstants.SUCCESS,res));
    }catch (Exception e){
        log.error("Error regenerating auth keys for merchant {} {}",merchant.getId(),e.getMessage());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomJsonResponse.error(HttpMessageConstants.SERVER_ERROR));
    }
}

}
