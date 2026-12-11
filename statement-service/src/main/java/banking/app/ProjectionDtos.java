package banking.app;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

final class ProjectionDtos {
    private ProjectionDtos() {}
    record Event(UUID eventId,UUID postingId,UUID accountId,UUID owner,
                 BigDecimal delta,String currency,String kind,Instant postedAt) {}
    record Entry(UUID postingId,UUID accountId,BigDecimal delta,String currency,String kind,
                 Instant postedAt) {
        static Entry from(LedgerEntry row) {
            return new Entry(row.postingId,row.accountId,row.delta,row.currency,row.kind,row.postedAt);
        }
    }
}
