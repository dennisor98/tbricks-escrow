package tbricks.escrow.controllers;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import tbricks.escrow.annotations.CustomController;
import tbricks.escrow.dto.req.CreateMerchantDto;

@CustomController
@RequestMapping("merchant")
public class MerchantController {
    @PostMapping("/register")
    public ResponseEntity<?> registerMerchant(@Valid @RequestBody CreateMerchantDto req){
        return null;
    }
}
