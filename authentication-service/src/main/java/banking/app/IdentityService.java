package banking.app;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
class IdentityService {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
    private final String dummyHash = encoder.encode(UUID.randomUUID().toString());
    private final IdentityRepository identities;
    private final JwtEncoder signer;
    private final String issuer;

    IdentityService(IdentityRepository identities, JwtEncoder signer,
                    @Value("${bank.security.issuer}") String issuer) {
        this.identities = identities;
        this.signer = signer;
        this.issuer = issuer;
    }

    IdentityDtos.Registration register(IdentityDtos.Credentials input, String role) {
        validatePassword(input.password());
        var row = identities.saveAndFlush(new Identity(normalize(input.username()),
            encoder.encode(input.password()), role));
        return new IdentityDtos.Registration(row.id, row.username, row.role);
    }

    IdentityDtos.Token login(IdentityDtos.Credentials input) {
        validatePassword(input.password());
        var row = identities.findByUsername(normalize(input.username())).orElse(null);
        boolean matches = encoder.matches(input.password(), row == null ? dummyHash : row.passwordHash);
        if (row == null || !matches) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        var now = Instant.now();
        var claims = JwtClaimsSet.builder().issuer(issuer).subject(row.id.toString()).issuedAt(now)
            .expiresAt(now.plusSeconds(900)).audience(List.of("banking-api"))
            .claim("roles", List.of(row.role)).id(UUID.randomUUID().toString()).build();
        return new IdentityDtos.Token(signer.encode(JwtEncoderParameters.from(claims)).getTokenValue(), "Bearer", 900);
    }

    private static String normalize(String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    private static void validatePassword(String password) {
        if (password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must have at least 12 characters and at most 72 UTF-8 bytes");
        }
    }
}

@Configuration
class SigningConfiguration {
    @Bean
    JwtEncoder signer(@Value("${bank.security.public-key}") String publicFile,
                      @Value("${BANK_PRIVATE_KEY:keys/private.pem}") String privateFile) throws Exception {
        var rsa = new RSAKey.Builder(KeyFiles.publicKey(publicFile))
            .privateKey(KeyFiles.privateKey(privateFile)).build();
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(rsa)));
    }

    @Bean
    ApplicationRunner bootstrapAdmin(IdentityRepository identities, IdentityService service,
                                    @Value("${BANK_ADMIN_PASSWORD:}") String password) {
        return args -> {
            if (!password.isBlank() && identities.findByUsername("bank-admin").isEmpty()) {
                service.register(new IdentityDtos.Credentials("bank-admin", password), "ADMIN");
            }
        };
    }
}
