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
class BeneficiaryService {
    private final BeneficiaryRepository rows;
    private final AccountClient accounts;
    private final String internalToken;
    BeneficiaryService(BeneficiaryRepository rows, AccountClient accounts, @org.springframework.beans.factory.annotation.Value("${bank.security.internal-token}") String internalToken) {
        this.rows = rows;
        this.accounts = accounts;
        this.internalToken = internalToken;
    }
    Beneficiary get(UUID id) {
        return rows.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found"));
    }
    List<BeneficiaryDtos.View> list(UUID owner) {
        return rows.findTop100ByOwnerOrderByCreatedAtDesc(owner).stream().map(BeneficiaryDtos.View::from).toList();
    }
    @Transactional
    BeneficiaryDtos.View save(UUID owner, BeneficiaryDtos.Request input, String bearer) {
        var target = accounts.lookup(input.targetAccountId(), bearer, internalToken);
        if (target.owner().equals(owner)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use a different customer account");
        }
        var row = new Beneficiary(UUID.randomUUID(), owner, input.nickname(), input.targetAccountId());
        return BeneficiaryDtos.View.from(rows.saveAndFlush(row));
    }
}
