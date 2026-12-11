package banking.app;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="notification_entries")
class LedgerEntry {
    @Id UUID eventId;
    UUID postingId;
    UUID accountId;
    UUID owner;
    @Column(precision=18,scale=2) BigDecimal delta;
    String currency;
    String kind;
    Instant postedAt;
    protected LedgerEntry() {}
}
