package tbricks.escrow.dto.res;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
public class MpesaResponse  implements Serializable {

    @JsonProperty("MerchantRequestID")
    private String MerchantRequestID;

    @JsonProperty("CheckoutRequestID")
    private String CheckoutRequestID;

    @JsonProperty("ResponseCode")
    private String ResponseCode;

    @JsonProperty("ResponseDescription")
    private String ResponseDescription;

    @JsonProperty("CustomerMessage")
    private String CustomerMessage;



}