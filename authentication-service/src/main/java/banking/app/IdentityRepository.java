package banking.app;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface IdentityRepository extends JpaRepository<Identity,UUID> {
    Optional<Identity> findByUsername(String username);
}
