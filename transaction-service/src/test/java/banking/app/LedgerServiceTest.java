package banking.app;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class LedgerServiceTest {
    @Test void acceptsMoneyWithAtMostTwoDecimalPlaces() {
        assertDoesNotThrow(()->LedgerService.validateAmount(new BigDecimal("123.45")));
        assertThrows(ResponseStatusException.class,()->LedgerService.validateAmount(new BigDecimal("0.001")));
        assertThrows(ResponseStatusException.class,()->LedgerService.validateAmount(new BigDecimal("-4")));
    }
    @Test void rejectsAccessToAnotherCustomersAccount() {
        var jwt=Jwt.withTokenValue("fixture").header("alg","RS256").subject(UUID.randomUUID().toString()).build();
        assertThrows(ResponseStatusException.class,()->Access.owner(jwt,UUID.randomUUID()));
    }
}
