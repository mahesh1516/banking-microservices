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
@Table(name = "accounts")
class Account {
    @Id UUID id;
    UUID owner;
    Instant createdAt;
    @Enumerated(EnumType.STRING)
    Account.Kind kind;
    String currency;
    enum Kind { SAVINGS, CHECKING }
    protected Account() {}
    Account(UUID id, UUID owner, Account.Kind kind, String currency) {
        this.id = id;
        this.owner = owner;
        this.createdAt = Instant.now();
        this.kind = kind;
        this.currency = currency;
    }

}
