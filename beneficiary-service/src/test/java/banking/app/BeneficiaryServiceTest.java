package banking.app;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BeneficiaryServiceTest {
    @Test void rejectsCustomersOwnAccount() {
        var accounts=mock(AccountClient.class);
        var repo=mock(BeneficiaryRepository.class);
        var owner=UUID.randomUUID();
        var account=UUID.randomUUID();
        when(accounts.lookup(account,"Bearer demo","internal")).thenReturn(new AccountClient.AccountInfo(account,owner,"INR"));
        var svc=new BeneficiaryService(repo,accounts,"internal");
        assertThrows(ResponseStatusException.class,()->svc.save(owner,new BeneficiaryDtos.Request("Me",account),"Bearer demo"));
        verifyNoInteractions(repo);
    }
}
