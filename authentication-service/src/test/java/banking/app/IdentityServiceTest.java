package banking.app;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class IdentityServiceTest {
    @Test void storesAHashAndNormalizesTheUsername() {
        var repo=mock(IdentityRepository.class);
        when(repo.saveAndFlush(any(Identity.class))).thenAnswer(x -> x.getArgument(0));
        var service=new IdentityService(repo,mock(JwtEncoder.class),"test");
        var result=service.register(new IdentityDtos.Credentials("Alice","sample-secret-42"),"CUSTOMER");
        assertEquals("alice",result.username());
        verify(repo).saveAndFlush(argThat(identity -> !identity.passwordHash.equals("sample-secret-42")));
    }
    @Test void rejectsUnknownLogin() {
        var repo=mock(IdentityRepository.class);
        when(repo.findByUsername("alice")).thenReturn(Optional.empty());
        var service=new IdentityService(repo,mock(JwtEncoder.class),"test");
        var e=assertThrows(ResponseStatusException.class,()->service.login(new IdentityDtos.Credentials("Alice","sample-secret-42")));
        assertEquals(401,e.getStatusCode().value());
    }
}
