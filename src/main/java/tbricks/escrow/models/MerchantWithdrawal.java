package tbricks.escrow.models;

import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.io.Serializable;

public class MerchantWithdrawal extends BaseEscModel implements Serializable {
    @ManyToOne
    @JoinColumn(name = "merchant_id")
    private Merchant merchant;

    @Column
    private String requestId;

    @Column
    private Boolean completed;

    @Column
    private String completedTime;

    @Column
    private String txId;

    @Column
    private String txPayload;
}
