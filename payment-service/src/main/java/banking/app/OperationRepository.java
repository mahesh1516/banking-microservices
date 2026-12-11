package banking.app;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface OperationRepository extends JpaRepository<Operation,UUID> {
    Optional<Operation> findByOwnerAndRequestKey(UUID owner,String requestKey);
}
