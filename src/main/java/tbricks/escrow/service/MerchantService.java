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
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import tbricks.escrow.constants.ConfigConstants;
import tbricks.escrow.constants.HttpMessageConstants;
import tbricks.escrow.dto.RedisOtpValue;
import tbricks.escrow.dto.req.CreateMerchantDto;
import tbricks.escrow.dto.req.UpdateMerchantBankDetailDto;
import tbricks.escrow.dto.req.VerifyOTPDto;
import tbricks.escrow.dto.res.BankDetailResObject;
import tbricks.escrow.dto.res.CreateMerchantResponse;
import tbricks.escrow.dto.res.GetOtpResponse;
import tbricks.escrow.dto.res.MerchantBankDetailsUpdateResponse;
import tbricks.escrow.enums.AccountType;
import tbricks.escrow.enums.BusinessType;
import tbricks.escrow.models.Merchant;
import tbricks.escrow.models.MerchantBankDetail;
import tbricks.escrow.repository.MerchantBankDetailRepository;
import tbricks.escrow.repository.MerchantRepository;
import tbricks.escrow.repository.MerchantWalletRepository;
import tbricks.escrow.utility.AccountTypeConverter;
import tbricks.escrow.utility.BusinessTypeConverter;
import tbricks.escrow.utility.CustomJsonResponse;

import java.time.Duration;
import java.util.Optional;

@Slf4j
@Service
public class MerchantService {
    @Autowired
    private MerchantRepository merchantRepository;
    @Autowired
    private MerchantBankDetailRepository bankDetailRepository;
    @Autowired
    private MerchantWalletRepository walletRepository;
    @Autowired
    private RedisTemplate<String,String> redisTemplate;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private Gson gson;

  public ResponseEntity<CustomJsonResponse<GetOtpResponse>> registerMerchant(@Valid CreateMerchantDto req) throws JsonProcessingException {
      String primaryMobileNumber = req.getPrimaryPhoneNumber();
      String countryCode =  req.getCountryCode();
      String secondaryMobileNumber =  req.getSecondaryPhoneNumber();
      String registrationNumber =  req.getRegistrationNo();
      String businessName =  req.getBusinessName();
      Integer businessType =  req.getBusinessType();



      if(primaryMobileNumber.length() < 9 || (secondaryMobileNumber !=null && secondaryMobileNumber.length() < 9)){
          return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                  .body(CustomJsonResponse.error(HttpMessageConstants.INVALID_PHONE_FORMAT));
      }
      String primaryNumberSubStr = primaryMobileNumber.substring(primaryMobileNumber.length() -9);

      String otpStr =   redisTemplate.opsForValue().get(ConfigConstants.REDIS_MERCHANT_VERIF_OTP_PREFIX+primaryNumberSubStr);
      if(otpStr != null){
          return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                  .body(CustomJsonResponse.error(HttpMessageConstants.TOO_SOON_REQUEST));
      }

      String secondaryMobileSubStr = secondaryMobileNumber !=null ? secondaryMobileNumber.substring(secondaryMobileNumber.length() - 9) : null;
      Optional<Merchant> merchantOptional = merchantRepository.findMerchantByPrimaryMobileNumberOrRegistrationNumberOrBusinessName(primaryNumberSubStr,registrationNumber,businessName);

      if(merchantOptional.isPresent()){
          return ResponseEntity.status(HttpStatus.CONFLICT)
                  .body(CustomJsonResponse.error(HttpMessageConstants.MERCHANT_CONFLICT));
      }
      BusinessType bsType = BusinessTypeConverter.fromCode(businessType);
      if(bsType == null){
          return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                  .body(CustomJsonResponse.error(HttpMessageConstants.INVALID_BUSINESS_TYPE));
      }
      Merchant merchant  =  new Merchant();
      merchant.setMerchantKey(UniqueKeyGenerator.generateUniqueKey(10));
      merchant.setMerchantSecret(UniqueKeyGenerator.generateUniqueKey(32));
      merchant.setBusinessName(businessName);
      merchant.setPrimaryMobileNumber(primaryNumberSubStr);
      merchant.setSecondaryMobileNumber(secondaryMobileSubStr);
      merchant.setCountryCode(countryCode);

      String code =  UniqueKeyGenerator.generateOTP(4);
      String hash = UniqueKeyGenerator.generateOTPHash();

      RedisOtpValue value =  new RedisOtpValue();
      value.setCode(code);
      value.setMerchant(merchant);

      log.info("code {}",code);
      String valueStr =  objectMapper.writeValueAsString(value);
      try {
          redisTemplate.opsForValue().set(ConfigConstants.REDIS_MERCHANT_VERIF_OTP_PREFIX+hash,valueStr, Duration.ofMinutes(10));
          redisTemplate.opsForValue().set(ConfigConstants.REDIS_MERCHANT_VERIF_OTP_PREFIX+primaryNumberSubStr,primaryNumberSubStr,Duration.ofMinutes(2));
          //call sms sender service here

          GetOtpResponse response = new GetOtpResponse();
          response.setHash(hash);

          log.info("merchant onboarding request cached for verification {}",merchant);
          return ResponseEntity.status(HttpStatus.OK)
                  .body(CustomJsonResponse.success(HttpMessageConstants.OTP_SENT,response));
      }catch (Exception e){
          log.error("Failed to cache merchant data {} {}",merchant,e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomJsonResponse.error(HttpMessageConstants.SERVER_ERROR));
      }


  }

  public ResponseEntity<CustomJsonResponse<CreateMerchantResponse>> verifyMerchantAccount(@Valid VerifyOTPDto req){
      String otpStr = redisTemplate.opsForValue().get(ConfigConstants.REDIS_MERCHANT_VERIF_OTP_PREFIX+req.getHash());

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
            try{

         Merchant savedMerchant = merchantRepository.save(merchant);
         CreateMerchantResponse response =  new CreateMerchantResponse();
         response.setMerchantId(savedMerchant.getId());
         response.setBusinessName(savedMerchant.getBusinessName());
         response.setBusinessType(null);

         log.info("merchant created {}", savedMerchant.getId());
          return ResponseEntity.status(HttpStatus.OK)
                  .body(CustomJsonResponse.success(HttpMessageConstants.MERCHANT_CREATE_SUCCESS,response));

      }catch (Exception ex){
          log.error("Error creating merchant {}",ex.getMessage());
         return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                 .body(CustomJsonResponse.error(HttpMessageConstants.SERVER_ERROR));
      }
  }

 public ResponseEntity<CustomJsonResponse<MerchantBankDetailsUpdateResponse>> updateMerchantBank(@Valid UpdateMerchantBankDetailDto req){
      Merchant merchant = (Merchant) SecurityContextHolder.getContext().getAuthentication().getPrincipal();


      //ensure PAY_BILL type have sub account no.
     if(AccountTypeConverter.fromCode(req.getAccType()).equals(AccountType.PAY_BILL) && req.getSubAccNumber() == null ){
         return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                 .body(CustomJsonResponse.error(HttpMessageConstants.MISSING_SUB_ACC));
     }
      Optional<MerchantBankDetail> bankDetailOptional =  bankDetailRepository.findMerchantBankDetailByMerchant(merchant);
      if(bankDetailOptional.isPresent()){
          MerchantBankDetail bankDetail =  bankDetailOptional.get();
          bankDetail.setAccNumber(req.getAccNumber());
          bankDetail.setSubAccNumber(req.getSubAccNumber());
          bankDetail.setAccountType(AccountTypeConverter.fromCode(req.getAccType()));

          try{
           MerchantBankDetail savedBankDetail =    bankDetailRepository.save(bankDetail);
           log.info("Merchant bank details updated {}",merchant.getId());

              MerchantBankDetailsUpdateResponse response =  new MerchantBankDetailsUpdateResponse();
              response.setMerchantId(merchant.getId());
              response.setAccountType(savedBankDetail.getAccountType());
              response.setAccountNumber(savedBankDetail.getAccNumber());

              return ResponseEntity.status(HttpStatus.OK)
                      .body(CustomJsonResponse.success(HttpMessageConstants.SUCCESS,response));
          }catch (Exception ex){
              log.error("Error update merchant bank details {}", ex.getMessage());
              return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                      .body(CustomJsonResponse.error(HttpMessageConstants.SERVER_ERROR));
          }
      }
      MerchantBankDetail bankDetail =  new MerchantBankDetail();
      bankDetail.setMerchant(merchant);
      bankDetail.setIsActive(true);
      bankDetail.setAccNumber(req.getAccNumber());
      bankDetail.setAccountType(AccountTypeConverter.fromCode(req.getAccType()));
      bankDetail.setSubAccNumber(req.getSubAccNumber());

      try{
          MerchantBankDetail savedBankDetail =    bankDetailRepository.save(bankDetail);
          log.info("Merchant bank details updated {}",merchant.getId());

          MerchantBankDetailsUpdateResponse response =  new MerchantBankDetailsUpdateResponse();
          response.setMerchantId(merchant.getId());
          response.setAccountType(savedBankDetail.getAccountType());
          response.setAccountNumber(savedBankDetail.getAccNumber());

          return ResponseEntity.status(HttpStatus.OK)
                  .body(CustomJsonResponse.success(HttpMessageConstants.SUCCESS,response));
      }catch (Exception ex){
          log.error("Error update merchant bank details {}", ex.getMessage());
          return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                  .body(CustomJsonResponse.error(HttpMessageConstants.SERVER_ERROR));
      }
 }

 public ResponseEntity<CustomJsonResponse<BankDetailResObject>> getMerchantBankDetails(){
     Merchant merchant = (Merchant) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
     Optional<MerchantBankDetail> bankDetailOptional =  bankDetailRepository.findMerchantBankDetailByMerchant(merchant);
     if(bankDetailOptional.isEmpty()){
         return  ResponseEntity.status(HttpStatus.OK)
                 .body(CustomJsonResponse.success(HttpMessageConstants.SUCCESS,new BankDetailResObject()));
     }

     MerchantBankDetail bankDetail =  bankDetailOptional.get();
     BankDetailResObject response =  new BankDetailResObject();

     response.setId(bankDetail.getId());
     response.setAccountType(AccountTypeConverter.toCode(bankDetail.getAccountType()));
     response.setMerchantId(merchant.getId());
     response.setAccountNumber(bankDetail.getAccNumber());

      return ResponseEntity.status(HttpStatus.OK)
              .body(CustomJsonResponse.success(HttpMessageConstants.SUCCESS,response));
 }
}
