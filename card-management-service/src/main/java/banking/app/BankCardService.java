package banking.app;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@Service
class BankCardService {
    private final BankCardRepository rows;
    private final AccountClient accounts;
    private final String internalToken;
    BankCardService(BankCardRepository rows, AccountClient accounts, @org.springframework.beans.factory.annotation.Value("${bank.security.internal-token}") String internalToken) {
        this.rows = rows;
        this.accounts = accounts;
        this.internalToken = internalToken;
    }
    BankCard get(UUID id) {
        return rows.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found"));
    }
    List<BankCardDtos.View> list(UUID owner) {
        return rows.findTop100ByOwnerOrderByCreatedAtDesc(owner).stream().map(BankCardDtos.View::from).toList();
    }
    @Transactional
    BankCardDtos.View save(UUID owner, BankCardDtos.Request input, String bearer) {
        accounts.owned(input.accountId(), bearer, internalToken);
        var row = new BankCard(UUID.randomUUID(), owner, input.accountId(), input.kind());
        return BankCardDtos.View.from(rows.saveAndFlush(row));
    }
    @Transactional
    BankCardDtos.View change(Jwt jwt, UUID id, String next) {
        var row = get(id);
        Access.owner(jwt, row.owner);
        if (!List.of("ACTIVE", "FROZEN").contains(next)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Invalid status transition");
        }
        row.status = next;
        return BankCardDtos.View.from(rows.saveAndFlush(row));
    }
}
