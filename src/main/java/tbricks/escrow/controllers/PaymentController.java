package tbricks.escrow.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import tbricks.escrow.annotations.CustomController;
import tbricks.escrow.annotations.PaymentInitFilter;
import tbricks.escrow.dto.req.PaymentInitReq;
import tbricks.escrow.dto.res.PaymentInitResponse;
import tbricks.escrow.service.PaymentService;
import tbricks.escrow.utility.CustomJsonResponse;

@CustomController
@RequestMapping("payment")
public class PaymentController {
    @Autowired
    private PaymentService paymentService;

    @PaymentInitFilter
    @PostMapping("/init")
    public ResponseEntity<CustomJsonResponse<PaymentInitResponse>> initiatePayment(
            @Valid @RequestBody PaymentInitReq req,
            @RequestHeader("x-api-key") String apiKey,
            @RequestHeader("x-api-secret") String apiSecret
            ){
        return paymentService.initiatePayment(req);
    }
}
