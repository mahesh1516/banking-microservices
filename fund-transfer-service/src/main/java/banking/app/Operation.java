package banking.app;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="transfer_requests")
class Operation {
    @Id UUID id;
    UUID owner;
    String requestKey;
    UUID source;
    UUID destination;
    @Column(precision=18,scale=2) BigDecimal amount;
    String description;
    UUID posting;
    Instant createdAt;
    protected Operation() {}
}
