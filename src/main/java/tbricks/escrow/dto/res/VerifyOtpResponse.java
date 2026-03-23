package tbricks.escrow.dto.res;

import lombok.Data;

@Data
public class VerifyOtpResponse {
    private String merchantId;
    private String access_token;
    private String refresh_token;
    private String businessName;
}
