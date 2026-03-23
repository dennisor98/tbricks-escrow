package tbricks.escrow.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tbricks.escrow.models.Merchant;
import tbricks.escrow.repository.MerchantRepository;
import tbricks.jwtauth.interfaces.UserDetailsAdapter;
import tbricks.escrow.models.User; // Your actual User entity
import tbricks.escrow.service.UserService;
import tbricks.escrow.repository.UserRepository;

import java.io.Serializable;
import java.util.Optional;

@Slf4j
@Component  // This makes it a Spring bean
public class UserDetailsAdapterImpl implements UserDetailsAdapter<Merchant> {

    @Autowired
    private MerchantRepository merchantRepository; // Or UserService

    @Override
    public Optional<Merchant> loadUserByUsername(String id) {
        // Try to parse as Long first (for ID), otherwise as username
        try {
            return merchantRepository.findById(id);
        } catch (Exception e) {
            log.error("Failed to fetch user {}",e.getMessage());
            return null;
        }
    }

    @Override
    public String getUserId(Merchant user) {
        return user.getId();
    }

    @Override
    public String getUsername(Merchant user) {
        return null;
    }

    @Override
    public boolean isUserEnabled(Merchant user) {
        return false;
    }

    @Override
    public Serializable getUserPrincipal(Merchant user) {
        return user;
    }



    @Override
    public Class<Merchant> getUserType() {
        return Merchant.class;
    }
}