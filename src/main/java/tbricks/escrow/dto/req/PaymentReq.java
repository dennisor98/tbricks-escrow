package tbricks.escrow.dto.req;


import lombok.Data;
import tbricks.escrow.models.Merchant;

@Data
public class PaymentReq {
    private String phone;
    private String orderId;
    private String requestId;
    private Integer amount;
    private String checkoutId;
    private Merchant merchant;
}
