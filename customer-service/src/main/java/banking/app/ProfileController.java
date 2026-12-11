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
@RestController
class ProfileController {
    private final ProfileService service;
    private final Access access;
    ProfileController(ProfileService service, Access access) {
        this.service = service;
        this.access = access;
    }
    @GetMapping("/api/customers")
    List<ProfileDtos.View> list(@AuthenticationPrincipal Jwt jwt) {
        return service.list(Access.subject(jwt));
    }
    @GetMapping("/api/customers/{id}")
    ProfileDtos.View get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        var row = service.get(id);
        Access.owner(jwt, row.owner);
        return ProfileDtos.View.from(row);
    }
    @PutMapping("/api/customers"+ "/me")
    @ResponseStatus(HttpStatus.OK)
    ProfileDtos.View save(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ProfileDtos.Request request) {
        return service.save(Access.subject(jwt), request, "Bearer " + jwt.getTokenValue());
    }
}
