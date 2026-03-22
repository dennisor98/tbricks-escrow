package tbricks.escrow.dto.res;

import lombok.Data;

@Data
public class CreateMerchantResponse {
    private String merchantId;
    private String businessName;
    private String businessType;
}
