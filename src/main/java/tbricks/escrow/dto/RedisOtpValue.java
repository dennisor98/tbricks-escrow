package tbricks.escrow.dto;

import lombok.Data;
import tbricks.escrow.models.Merchant;

@Data
public class RedisOtpValue {
    private String code;
    private Merchant merchant;
}
