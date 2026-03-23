package tbricks.escrow.dto.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetOTPReqDto {
    @NotNull
    private String mobileNumber;
}
