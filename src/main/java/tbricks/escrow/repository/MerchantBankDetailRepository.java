package tbricks.escrow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tbricks.escrow.models.Merchant;
import tbricks.escrow.models.MerchantBankDetail;

import java.util.Optional;

public interface MerchantBankDetailRepository extends JpaRepository<MerchantBankDetail,String> {
    Optional<MerchantBankDetail> findMerchantBankDetailByMerchant(Merchant merchant);
}
