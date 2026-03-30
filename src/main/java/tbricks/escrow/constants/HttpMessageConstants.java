package tbricks.escrow.constants;

import java.util.concurrent.TimeUnit;

public class HttpMessageConstants {
    public static final String MERCHANT_NOT_FOUND = "Could not find merchant";
    public static final String SUCCESS = "Success";
    public static final String MERCHANT_CONFLICT = "Merchant already registered";
    public static final String SERVER_ERROR = "Server error while processing request";
    public static final String INVALID_BUSINESS_TYPE = "Invalid business type";
    public static final String MERCHANT_CREATE_SUCCESS = "Merchant registered. Your account will be activated";
    public static final String MERCHANT_BANK_DETAILS_UPDATED = "Merchant bank details updated";
    public static final String INVALID_PHONE_FORMAT = "Invalid phone number format";
    public static final String MISSING_SUB_ACC = "This account type must have a sub account";
    public static final String OTP_EXPIRED_OR_NOT_REQUESTED = "OTP code expired or code not requested";
    public static final String TOO_SOON_REQUEST = "Code requested too soon. Please wait for "+ TimeUnit.MINUTES.toMillis(5);
    public static final String INVALID_OTP_CODE = "OTP code is invalid";
    public static final String OTP_SENT = "OTP sent to your phone number for verification";

}
