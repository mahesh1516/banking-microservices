package banking.app;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProfileServiceTest {
    @Test void updatesTheExistingProfileInsteadOfOpeningAnother() {
        var id=UUID.randomUUID();
        var row=new Profile(id,id,"Former Name","former@example.test","+910000000000");
        var repo=mock(ProfileRepository.class);
        when(repo.findById(id)).thenReturn(Optional.of(row));
        when(repo.saveAndFlush(row)).thenReturn(row);
        var result=new ProfileService(repo).save(id,new ProfileDtos.Request("Fictional Name","demo@example.test","+910000000001"),"");
        assertEquals(id,result.id());
        assertEquals("Fictional Name",result.fullName());
    }
}
