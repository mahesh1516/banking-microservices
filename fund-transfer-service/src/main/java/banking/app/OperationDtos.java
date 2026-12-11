package banking.app;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

final class OperationDtos {
    private OperationDtos() {}
    record Request(@NotNull UUID source, @NotNull UUID destination,
                   @NotNull @DecimalMin("0.01") @Digits(integer=14,fraction=2) BigDecimal amount,
                   @NotBlank @Size(max=140) String description) {}
    record LedgerRequest(UUID source,UUID destination,BigDecimal amount) {}
    record LedgerReceipt(UUID id) {}
    record View(UUID id,String status,UUID posting,UUID source,UUID destination,
                BigDecimal amount,String description,Instant createdAt) {
        static View from(Operation o) {
            return new View(o.id,o.posting==null?"PENDING":"POSTED",o.posting,o.source,o.destination,
                o.amount,o.description,o.createdAt);
        }
    }
}
