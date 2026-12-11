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
class LoanService {
    private final LoanRepository rows;
    LoanService(LoanRepository rows) {
        this.rows = rows;
    }
    Loan get(UUID id) {
        return rows.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found"));
    }
    List<LoanDtos.View> list(UUID owner) {
        return rows.findTop100ByOwnerOrderByCreatedAtDesc(owner).stream().map(LoanDtos.View::from).toList();
    }
    @Transactional
    LoanDtos.View save(UUID owner, LoanDtos.Request input, String bearer) {
        var row = new Loan(UUID.randomUUID(), owner, input.principal(), input.currency(), input.termMonths());
        return LoanDtos.View.from(rows.saveAndFlush(row));
    }
    @Transactional
    LoanDtos.View change(Jwt jwt, UUID id, String next) {
        var row = get(id);
        Access.owner(jwt, row.owner);
        if (!row.status.equals("PENDING") || !List.of("APPROVED", "REJECTED").contains(next)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Invalid status transition");
        }
        row.status = next;
        return LoanDtos.View.from(rows.saveAndFlush(row));
    }
}
