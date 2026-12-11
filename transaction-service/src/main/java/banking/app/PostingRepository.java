package banking.app;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface PostingRepository extends JpaRepository<Posting,UUID> {
    Optional<Posting> findByActorAndRequestKey(UUID actor, String requestKey);
}
