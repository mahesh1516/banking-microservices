package banking.app;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BankCardServiceTest {
    @Test void checksAccountOwnershipAndReturnsOnlyMaskedCardDetails() {
        var accounts=mock(AccountClient.class);
        var repo=mock(BankCardRepository.class);
        when(repo.saveAndFlush(any(BankCard.class))).thenAnswer(x->x.getArgument(0));
        var owner=UUID.randomUUID();
        var id=UUID.randomUUID();
        var card=new BankCardService(repo,accounts,"internal").save(owner,new BankCardDtos.Request(id,BankCard.Kind.VIRTUAL),"Bearer demo");
        verify(accounts).owned(id,"Bearer demo","internal");
        assertEquals("ACTIVE",card.status());
        assertTrue(card.lastFour().matches("[0-9]{4}"));
    }
}
