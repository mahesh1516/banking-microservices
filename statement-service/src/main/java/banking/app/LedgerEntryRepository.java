package banking.app;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface LedgerEntryRepository extends JpaRepository<LedgerEntry,UUID> {
    List<LedgerEntry> findTop100ByOwnerOrderByPostedAtDesc(UUID owner);
    List<LedgerEntry> findTop100ByOwnerAndAccountIdOrderByPostedAtDesc(UUID owner,UUID accountId);
}
