package banking.app;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="postings")
class Posting {
    @Id UUID id;
    UUID actor;
    String requestKey;
    UUID source;
    UUID destination;
    UUID sourceOwner;
    UUID destinationOwner;
    @Column(precision=18,scale=2) BigDecimal amount;
    String currency;
    String kind;
    Instant postedAt;

    protected Posting() {}

    Posting(UUID actor, String key, UUID source, UUID destination, UUID sourceOwner,
            UUID destinationOwner, BigDecimal amount, String currency, String kind) {
        this.id=UUID.randomUUID();
        this.actor=actor;
        this.requestKey=key;
        this.source=source;
        this.destination=destination;
        this.sourceOwner=sourceOwner;
        this.destinationOwner=destinationOwner;
        this.amount=amount;
        this.currency=currency;
        this.kind=kind;
        this.postedAt=Instant.now();
    }
}
