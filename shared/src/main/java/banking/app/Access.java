package banking.app;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
class Access {
    private final byte[] token;
    Access(@Value("${bank.security.internal-token}") String token) {
        if (token.length() < 32) throw new IllegalArgumentException("BANK_INTERNAL_TOKEN needs 32 characters");
        this.token = token.getBytes(StandardCharsets.UTF_8);
    }

    static UUID subject(Jwt jwt) {
        try { return UUID.fromString(jwt.getSubject()); }
        catch (IllegalArgumentException | NullPointerException e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unrecognized subject");
        }
    }

    static boolean admin(Jwt jwt) {
        var roles = jwt.getClaimAsStringList("roles");
        return roles != null && roles.contains("ADMIN");
    }

    static void owner(Jwt jwt, UUID owner) {
        if (!admin(jwt) && !subject(jwt).equals(owner)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Resource access denied");
        }
    }

    void internal(String presented) {
        if (presented == null || !MessageDigest.isEqual(token, presented.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Service authentication required");
        }
    }
}
