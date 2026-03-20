package tbricks.escrow.models;

import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;

import java.io.Serializable;

public class MerchantWallet extends BaseEscModel implements Serializable {
    @OneToOne
    @JoinColumn(name = "merchant_id")
    private Merchant merchant;

    @Column
    private String walletId;

    @Column
    private Boolean isActive;

    @Column
    private Double balance;
}
