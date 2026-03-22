package tbricks.escrow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tbricks.escrow.models.MerchantWithdrawal;

public interface MerchantWithdrawalRepository extends JpaRepository<MerchantWithdrawal,String> {
}
