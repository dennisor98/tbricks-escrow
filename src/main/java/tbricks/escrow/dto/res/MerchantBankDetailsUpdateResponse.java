package tbricks.escrow.dto.res;

import lombok.Data;
import tbricks.escrow.enums.AccountType;

@Data
public class MerchantBankDetailsUpdateResponse {
    private String merchantId;
    private AccountType accountType;
    private  String accountNumber;
}
