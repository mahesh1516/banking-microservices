package banking.app;

import jakarta.validation.constraints.*;
import java.util.UUID;

final class IdentityDtos {
    private IdentityDtos() {}
    record Credentials(@NotBlank @Pattern(regexp="[a-zA-Z0-9._-]{3,64}") String username,
                       @NotBlank @Size(min=12,max=72) String password) {}
    record Registration(UUID id, String username, String role) {}
    record Token(String accessToken, String tokenType, long expiresIn) {}
}
