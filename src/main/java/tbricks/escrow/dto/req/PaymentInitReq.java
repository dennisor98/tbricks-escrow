package tbricks.escrow.dto.req;


import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PaymentInitReq {
    @NotNull
    private String orderId;
    @NotNull
    private String phone;
    @NotNull
    private Integer amount;
}
