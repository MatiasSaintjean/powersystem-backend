package cl.powersystem.repository;
import cl.powersystem.domain.UserAccount; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface UserRepository extends JpaRepository<UserAccount,Long>{Optional<UserAccount> findByUsernameIgnoreCase(String username);}
