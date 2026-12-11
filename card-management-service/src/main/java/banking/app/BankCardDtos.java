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
final class BankCardDtos {
    private BankCardDtos() {}
    record Request(@NotNull UUID accountId, @NotNull BankCard.Kind kind) {}
    record View(UUID id, UUID owner, UUID accountId, BankCard.Kind kind , String status , String lastFour, Instant createdAt) {
        static View from(BankCard row) {
            return new View(row.id, row.owner, row.accountId, row.kind , row.status , row.lastFour, row.createdAt);
        }
    }
}
