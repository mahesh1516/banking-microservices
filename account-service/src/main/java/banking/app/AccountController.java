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
class AccountController {
    private final AccountService service;
    private final Access access;
    AccountController(AccountService service, Access access) {
        this.service = service;
        this.access = access;
    }
    @GetMapping("/api/accounts")
    List<AccountDtos.View> list(@AuthenticationPrincipal Jwt jwt) {
        return service.list(Access.subject(jwt));
    }
    @GetMapping("/api/accounts/{id}")
    AccountDtos.View get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        var row = service.get(id);
        Access.owner(jwt, row.owner);
        return AccountDtos.View.from(row);
    }
    @PostMapping("/api/accounts")
    @ResponseStatus(HttpStatus.CREATED)
    AccountDtos.View save(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AccountDtos.Request request) {
        return service.save(Access.subject(jwt), request, "Bearer " + jwt.getTokenValue());
    }
    @GetMapping("/internal/accounts/{id}")
    AccountDtos.View lookup(@PathVariable UUID id, @RequestHeader("X-Internal-Token") String token) {
        access.internal(token);
        return AccountDtos.View.from(service.get(id));
    }
    @GetMapping("/internal/accounts/{id}/owned")
    AccountDtos.View owned(@PathVariable UUID id, @RequestHeader("X-Internal-Token") String token,
                           @AuthenticationPrincipal Jwt jwt) {
        access.internal(token);
        return get(jwt, id);
    }
}
