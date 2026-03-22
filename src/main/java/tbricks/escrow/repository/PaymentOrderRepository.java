package tbricks.escrow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tbricks.escrow.models.PaymentOrder;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrder,String> {
}
