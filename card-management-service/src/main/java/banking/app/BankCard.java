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
@Entity
@Table(name = "cards")
class BankCard {
    @Id UUID id;
    UUID owner;
    Instant createdAt;
    UUID accountId;
    @Enumerated(EnumType.STRING)
    BankCard.Kind kind;
    @Version long version;
    String status;
    String lastFour;
    private static final java.security.SecureRandom RANDOM = new java.security.SecureRandom();
    enum Kind { DEBIT, VIRTUAL }
    protected BankCard() {}
    BankCard(UUID id, UUID owner, UUID accountId, BankCard.Kind kind) {
        this.id = id;
        this.owner = owner;
        this.createdAt = Instant.now();
        this.accountId = accountId;
        this.kind = kind;
        this.status = "ACTIVE";
        this.lastFour = String.format(java.util.Locale.ROOT, "%04d", RANDOM.nextInt(10000));
    }

}
