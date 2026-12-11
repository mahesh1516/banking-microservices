package banking.app;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

final class LedgerDtos {
    private LedgerDtos() {}
    record Amount(@NotNull @DecimalMin("0.01") @Digits(integer=14,fraction=2) BigDecimal amount) {}
    record Move(@NotNull UUID source, UUID destination,
                @NotNull @DecimalMin("0.01") @Digits(integer=14,fraction=2) BigDecimal amount) {}
    record Balance(UUID accountId, String currency, BigDecimal available) {}
    record Receipt(UUID id, UUID source, UUID destination, BigDecimal amount, String currency,
                   String kind, Instant postedAt) {
        static Receipt from(Posting p) {
            return new Receipt(p.id,p.source,p.destination,p.amount,p.currency,p.kind,p.postedAt);
        }
    }
    record Event(UUID eventId, UUID postingId, UUID accountId, UUID owner, BigDecimal delta,
                 String currency, String kind, Instant postedAt) {}
}
