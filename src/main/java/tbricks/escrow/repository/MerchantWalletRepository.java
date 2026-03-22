package tbricks.escrow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tbricks.escrow.models.MerchantWallet;

public interface MerchantWalletRepository extends JpaRepository<MerchantWallet,String> {
}
