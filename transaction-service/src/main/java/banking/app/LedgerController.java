package banking.app;

import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
class LedgerController {
    private final LedgerService ledger;
    private final Access access;

    LedgerController(LedgerService ledger, Access access) {
        this.ledger=ledger;
        this.access=access;
    }

    @GetMapping("/api/transactions/accounts/{id}/balance")
    LedgerDtos.Balance balance(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id) {
        return ledger.balance(jwt,id);
    }

    @GetMapping("/api/transactions/{id}")
    LedgerDtos.Receipt get(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id) {
        return LedgerDtos.Receipt.from(ledger.get(jwt,id));
    }

    @PostMapping("/api/transactions/accounts/{id}/deposit")
    @PreAuthorize("hasRole('ADMIN')")
    LedgerDtos.Receipt deposit(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,
            @RequestHeader("Idempotency-Key") String key,@Valid @RequestBody LedgerDtos.Amount input) {
        return ledger.move(jwt,"DEPOSIT","deposit-"+key,null,id,input.amount());
    }

    @PostMapping("/api/transactions/accounts/{id}/withdraw")
    LedgerDtos.Receipt withdraw(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,
            @RequestHeader("Idempotency-Key") String key,@Valid @RequestBody LedgerDtos.Amount input) {
        return ledger.move(jwt,"WITHDRAWAL","withdraw-"+key,id,null,input.amount());
    }

    @PostMapping("/internal/transactions/{kind}")
    LedgerDtos.Receipt post(@AuthenticationPrincipal Jwt jwt,@PathVariable String kind,
            @RequestHeader("X-Internal-Token") String token,@RequestHeader("Idempotency-Key") String key,
            @Valid @RequestBody LedgerDtos.Move input) {
        access.internal(token);
        if (!(kind.equals("transfer") && input.destination()!=null ||
              kind.equals("payment") && input.destination()==null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Unknown or invalid operation");
        }
        return ledger.move(jwt,kind.toUpperCase(java.util.Locale.ROOT),kind+"-"+key,
            input.source(),input.destination(),input.amount());
    }
}
