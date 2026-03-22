package tbricks.escrow.utility;

import tbricks.escrow.enums.AccountType;
import tbricks.escrow.enums.BusinessType;

public class AccountTypeConverter {
        public static AccountType fromCode(int accountTypeCode) {
            return switch (accountTypeCode) {
                case 1 -> AccountType.BANK;
                case 2 -> AccountType.TILL;
                case 3 -> AccountType.PAY_BILL;
                default -> null;
            };
        }

    public static Integer toCode(AccountType accountType) {
        return switch (accountType) {
            case  AccountType.BANK ->  1;
            case  AccountType.TILL -> 2;
            case  AccountType.PAY_BILL -> 3;
            default -> null;
        };
    }

}
