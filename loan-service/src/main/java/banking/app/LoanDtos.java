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
final class LoanDtos {
    private LoanDtos() {}
    record Request(@NotNull @DecimalMin("100.00") @Digits(integer=14,fraction=2) BigDecimal principal, @NotBlank @Pattern(regexp="INR|USD|EUR") String currency, @Min(3) @Max(360) int termMonths) {}
    record View(UUID id, UUID owner, BigDecimal principal, String currency, int termMonths , String status, Instant createdAt) {
        static View from(Loan row) {
            return new View(row.id, row.owner, row.principal, row.currency, row.termMonths , row.status, row.createdAt);
        }
    }
}
