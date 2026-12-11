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
@Table(name = "customers")
class Profile {
    @Id UUID id;
    UUID owner;
    Instant createdAt;
    String fullName;
    String email;
    String phone;

    protected Profile() {}
    Profile(UUID id, UUID owner, String fullName, String email, String phone) {
        this.id = id;
        this.owner = owner;
        this.createdAt = Instant.now();
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
    }
    void update(String fullName, String email, String phone) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
    }
}
