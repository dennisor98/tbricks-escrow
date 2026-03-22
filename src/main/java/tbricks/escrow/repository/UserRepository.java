package tbricks.escrow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tbricks.escrow.models.User;

public interface UserRepository extends JpaRepository<User,String> {
}
