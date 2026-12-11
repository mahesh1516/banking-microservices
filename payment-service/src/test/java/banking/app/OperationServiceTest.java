package banking.app;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OperationServiceTest {
    @Test void rejectsAnInvalidDestinationBeforePersistence() {
        var db=mock(JdbcTemplate.class);
        var service=new OperationService(db,mock(OperationRepository.class),mock(LedgerClient.class),"internal-test");
        var id=UUID.randomUUID();
        var input=new OperationDtos.Request(id,UUID.randomUUID(),new BigDecimal("10.00"),"Test");
        assertThrows(ResponseStatusException.class,()->service.execute(null,"key",input));
        verifyNoInteractions(db);
    }
}
