package tbricks.escrow.models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;


@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "merchant_pin")
@Data
public class MerchantPin extends BaseEscModel implements Serializable {
    @OneToOne
    @JoinColumn(name = "merchant_id")
    private Merchant merchant;

    @Column
    private String pin;

}
