package tbricks.escrow.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import tbricks.escrow.annotations.CustomController;
import tbricks.escrow.dto.req.CreateMerchantDto;
import tbricks.escrow.dto.req.UpdateMerchantBankDetailDto;
import tbricks.escrow.dto.req.VerifyOTPDto;
import tbricks.escrow.dto.res.*;
import tbricks.escrow.service.MerchantService;
import tbricks.escrow.utility.CustomJsonResponse;

@CustomController
@RequestMapping("merchant")

public class MerchantController {
    @Autowired
    private MerchantService merchantService;

    @PostMapping("/register")
    public ResponseEntity<CustomJsonResponse<GetOtpResponse>> registerMerchant(@Valid @RequestBody CreateMerchantDto req) throws JsonProcessingException {
        return merchantService.registerMerchant(req);
    }

    @PostMapping("verify-phone")
    public ResponseEntity<CustomJsonResponse<CreateMerchantResponse>> verifyOTP(@Valid @RequestBody VerifyOTPDto req) {
        return merchantService.verifyMerchantAccount(req);
    }

    @PostMapping("bank-details")
    public ResponseEntity<CustomJsonResponse<MerchantBankDetailsUpdateResponse>> updateMerchantBankDetails(@Valid @RequestBody UpdateMerchantBankDetailDto req){
        return merchantService.updateMerchantBank(req);
    }

    @GetMapping("bank-details")
    public ResponseEntity<CustomJsonResponse<BankDetailResObject>> getMerchantBankDetails(){
        return merchantService.getMerchantBankDetails();
    }
}
