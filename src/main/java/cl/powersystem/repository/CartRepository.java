package cl.powersystem.repository;
import cl.powersystem.domain.Cart; import org.springframework.data.jpa.repository.JpaRepository;
public interface CartRepository extends JpaRepository<Cart,Long>{}
