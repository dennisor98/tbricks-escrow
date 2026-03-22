package tbricks.escrow.models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name="merchant_withdrawals")
@Data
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
