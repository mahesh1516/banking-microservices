package banking.app;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RouteServiceTest {
    @Test void exposesTheConfiguredInventoryInStableOrder() {
        var repo=mock(RouteRepository.class);
        var route=new RouteEntry();
        route.id="account";
        route.publicPath="/api/accounts";
        route.targetService="account-service";
        when(repo.findAll(Sort.by("id"))).thenReturn(List.of(route));
        assertEquals(new RouteDtos.View("account","/api/accounts","account-service"),
            new RouteService(repo).inventory().get(0));
    }
}
