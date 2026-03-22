package tbricks.escrow.dto.req;


import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateMerchantDto {
    @NotNull
    private String businessName;

    @NotNull
    private Integer businessType;

    @NotNull
    private String registrationNo;

    @NotNull
    private String primaryPhoneNumber;

    private String countryCode;

    private String secondaryPhoneNumber;


}
