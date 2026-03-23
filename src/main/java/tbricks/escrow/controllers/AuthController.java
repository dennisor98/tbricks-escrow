package tbricks.escrow.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import tbricks.escrow.annotations.CustomController;
import tbricks.escrow.dto.req.GetOTPReqDto;
import tbricks.escrow.dto.req.VerifyOTPDto;
import tbricks.escrow.dto.res.GetOtpResponse;
import tbricks.escrow.dto.res.MerchantAuthDetailsRes;
import tbricks.escrow.dto.res.VerifyOtpResponse;
import tbricks.escrow.service.AuthService;
import tbricks.escrow.utility.CustomJsonResponse;

@CustomController
@RequestMapping("auth")
public class AuthController {
    @Autowired
    private AuthService authService;

    @PostMapping("/get-otp")
    public ResponseEntity<CustomJsonResponse<GetOtpResponse>> getOTP(@Valid @RequestBody GetOTPReqDto req) throws JsonProcessingException {
        return authService.getOTP(req);
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<CustomJsonResponse<VerifyOtpResponse>> verifyOTP(@Valid @RequestBody VerifyOTPDto req) {
        return authService.verifyOTP(req);
    }

    @PostMapping("/merchant/generateAuthKeys")
    public ResponseEntity<CustomJsonResponse<MerchantAuthDetailsRes>> getMerchantAuthDetails(){
        return authService.getMerchantAuthDetails();
    }

}
