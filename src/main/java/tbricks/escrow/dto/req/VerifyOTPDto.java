package tbricks.escrow.dto.req;

import lombok.Data;

@Data
public class VerifyOTPDto {
    private String hash;
    private String code;
}
