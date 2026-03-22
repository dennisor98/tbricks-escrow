package tbricks.escrow.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tbricks.jwtauth.interfaces.UserDetailsAdapter;
import tbricks.escrow.models.User; // Your actual User entity
import tbricks.escrow.service.UserService;
import tbricks.escrow.repository.UserRepository;

import java.io.Serializable;
import java.util.Optional;

@Slf4j
@Component  // This makes it a Spring bean
public class UserDetailsAdapterImpl implements UserDetailsAdapter<User> {

    @Autowired
    private UserRepository userRepository; // Or UserService

    @Override
    public Optional<User> loadUserByUsername(String id) {
        // Try to parse as Long first (for ID), otherwise as username
        try {
            return userRepository.findById(id);
        } catch (Exception e) {
            log.error("Failed to fetch user {}",e.getMessage());
            return null;
        }
    }

    @Override
    public String getUserId(User user) {
        return user.getId().toString();
    }

    @Override
    public String getUsername(User user) {
        return user.getUsername();
    }

    @Override
    public boolean isUserEnabled(User user) {
        return user.isEnabled();
    }

    @Override
    public Serializable getUserPrincipal(User user) {
        // Return the user object or create Spring Security UserDetails
        return user;
    }

    @Override
    public Class<User> getUserType() {
        return User.class;
    }
}