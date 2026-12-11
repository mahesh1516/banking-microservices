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
final class ProfileDtos {
    private ProfileDtos() {}
    record Request(@NotBlank @Size(max=100) String fullName, @NotBlank @Email @Size(max=200) String email, @NotBlank @Pattern(regexp="[+0-9 -]{7,24}") String phone) {}
    record View(UUID id, UUID owner, String fullName, String email, String phone, Instant createdAt) {
        static View from(Profile row) {
            return new View(row.id, row.owner, row.fullName, row.email, row.phone, row.createdAt);
        }
    }
}
