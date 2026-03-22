package tbricks.escrow.models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "merchant_wallet")
@Data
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
