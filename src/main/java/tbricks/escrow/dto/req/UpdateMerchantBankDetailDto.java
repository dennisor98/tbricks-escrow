package tbricks.escrow.dto.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateMerchantBankDetailDto {
    @NotNull
    private Integer accType;

    @NotNull
    private String accNumber;

    private String subAccNumber;
}
