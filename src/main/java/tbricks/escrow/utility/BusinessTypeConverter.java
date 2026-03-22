package tbricks.escrow.utility;

import tbricks.escrow.enums.BusinessType;

public class BusinessTypeConverter {
    public static BusinessType fromCode(int businessTypeCode) {
        return switch (businessTypeCode) {
            case 1 -> BusinessType.SOLE_PROPRIETOR;
            case 2 -> BusinessType.PARTNERSHIP;
            case 3 -> BusinessType.LIMITED_LIABILITY;
            case 4 -> BusinessType.UNLIMITED_LIABILITY;
            default -> null;
        };
    }
}
