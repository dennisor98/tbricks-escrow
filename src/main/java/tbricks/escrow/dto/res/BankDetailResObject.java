package tbricks.escrow.dto.res;

import lombok.Data;

@Data
public class BankDetailResObject {
  private String id;
  private String merchantId;
  private Integer accountType;
  private String accountNumber;
}
