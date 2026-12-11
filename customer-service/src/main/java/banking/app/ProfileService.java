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
class ProfileService {
    private final ProfileRepository rows;
    ProfileService(ProfileRepository rows) {
        this.rows = rows;
    }
    Profile get(UUID id) {
        return rows.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found"));
    }
    List<ProfileDtos.View> list(UUID owner) {
        return rows.findTop100ByOwnerOrderByCreatedAtDesc(owner).stream().map(ProfileDtos.View::from).toList();
    }
    @Transactional
    ProfileDtos.View save(UUID owner, ProfileDtos.Request input, String bearer) {
        var row = rows.findById(owner).orElseGet(() -> new Profile(owner, owner, input.fullName(), input.email(), input.phone()));
        row.update(input.fullName(), input.email(), input.phone());
        return ProfileDtos.View.from(rows.saveAndFlush(row));
    }
}
