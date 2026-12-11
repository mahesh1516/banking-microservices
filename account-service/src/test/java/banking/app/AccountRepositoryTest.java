package banking.app;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties={"spring.jpa.hibernate.ddl-auto=create-drop","spring.flyway.enabled=false",
    "spring.cloud.config.enabled=false","eureka.client.enabled=false"})
class AccountRepositoryTest {
    @Autowired AccountRepository accounts;
    @Test void queriesOnlyTheRequestedOwner() {
        var owner=UUID.randomUUID();
        var id=UUID.randomUUID();
        accounts.saveAndFlush(new Account(id,owner,Account.Kind.SAVINGS,"INR"));
        accounts.saveAndFlush(new Account(UUID.randomUUID(),UUID.randomUUID(),Account.Kind.CHECKING,"USD"));
        assertEquals(id,accounts.findTop100ByOwnerOrderByCreatedAtDesc(owner).get(0).id);
        assertEquals(1,accounts.findTop100ByOwnerOrderByCreatedAtDesc(owner).size());
    }
}
