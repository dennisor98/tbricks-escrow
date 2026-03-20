package tbricks.escrow.models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tbricks.escrow.enums.AccountType;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "merchant_bank_details")
@Data
public class MerchantBankDetail extends BaseEscModel implements Serializable {
    @OneToOne
    @JoinColumn(name = "merchant_id")
    private Merchant merchant;

    @Column(nullable = false)
    private AccountType accountType;

    @Column(nullable = false)
    private String accNumber;

    @Column(nullable = true)
    private String subAccNumber;

    @Column
    private Boolean isActive;
}
