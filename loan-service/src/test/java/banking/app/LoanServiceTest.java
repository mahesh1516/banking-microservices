package banking.app;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LoanServiceTest {
    @Test void approvalIsAOneWayTransition() {
        var repo=mock(LoanRepository.class);
        var row=new Loan(UUID.randomUUID(),UUID.randomUUID(),new BigDecimal("5000"),"INR",12);
        when(repo.findById(row.id)).thenReturn(Optional.of(row));
        when(repo.saveAndFlush(row)).thenReturn(row);
        var operator=Jwt.withTokenValue("demo").header("alg","RS256").subject(UUID.randomUUID().toString())
            .claim("roles",List.of("ADMIN")).build();
        var service=new LoanService(repo);
        assertEquals("APPROVED",service.change(operator,row.id,"APPROVED").status());
        assertThrows(ResponseStatusException.class,()->service.change(operator,row.id,"REJECTED"));
    }
}
