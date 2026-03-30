package tbricks.escrow.models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tbricks.escrow.enums.PaymentType;

import java.io.Serializable;
import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
@Entity
@Table(name = "payment_orders")
public class PaymentOrder extends BaseEscModel implements Serializable {
    @ManyToOne()
    @JoinColumn(name = "merchant_id",nullable = false)
    private Merchant merchant;

    @Column
    private Integer amount;

    @Column
    private String checkoutId;

    @Column
    private String requestId;

    @Column
    private String orderId;

    @Column
    private String transactionId;

    @Column
    private Boolean completed;

    @Column
    private Date completedAt;

    @Column
    private PaymentType paymentType;
}
