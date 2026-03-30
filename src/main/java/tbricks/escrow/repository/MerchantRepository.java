package tbricks.escrow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tbricks.escrow.models.Merchant;

import java.util.Optional;

public interface MerchantRepository extends JpaRepository<Merchant,String> {
    Optional<Merchant> findMerchantByPrimaryMobileNumberOrRegistrationNumberOrBusinessName(String primaryMobileNumber, String registrationNumber, String businessName);
    Optional<Merchant> findMerchantByPrimaryMobileNumber(String mobileNumber);
    Optional<Merchant> findMerchantByMerchantKeyAndMerchantSecret(String merchantKey,String merchantSecret);
}
