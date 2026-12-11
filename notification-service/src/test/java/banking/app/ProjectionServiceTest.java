package banking.app;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProjectionServiceTest {
    @Test void filtersRecordsByBothOwnerAndAccount() {
        var repo=mock(LedgerEntryRepository.class);
        var svc=new ProjectionService(mock(JdbcTemplate.class),new ObjectMapper(),repo);
        var owner=UUID.randomUUID();
        var account=UUID.randomUUID();
        when(repo.findTop100ByOwnerAndAccountIdOrderByPostedAtDesc(owner,account)).thenReturn(List.of());
        assertTrue(svc.list(owner,account).isEmpty());
        verify(repo).findTop100ByOwnerAndAccountIdOrderByPostedAtDesc(owner,account);
    }
}
