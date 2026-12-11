package banking.app;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
class SecurityConfig {
    @Bean
    JwtDecoder jwtDecoder(@Value("${bank.security.public-key}") String key,
                          @Value("${bank.security.issuer}") String issuer) throws Exception {
        var decoder = NimbusJwtDecoder.withPublicKey(KeyFiles.publicKey(key)).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithValidators(
            new org.springframework.security.oauth2.jwt.JwtIssuerValidator(issuer),
            new org.springframework.security.oauth2.jwt.JwtClaimValidator<java.util.List<String>>(
                "aud", aud -> aud != null && aud.contains("banking-api"))));
        return decoder;
    }

    @Bean
    @Order(1)
    @ConditionalOnProperty(name = "bank.security.gateway", havingValue = "true")
    SecurityFilterChain infrastructure(HttpSecurity http,
            @Value("${bank.security.config-user}") String username,
            @Value("${bank.security.config-password}") String password) throws Exception {
        var user = User.withUsername(username).password("{noop}" + password).roles("INFRA").build();
        return http.securityMatcher("/config/**", "/eureka/**")
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .userDetailsService(new InMemoryUserDetailsManager(user))
            .authorizeHttpRequests(a -> a.anyRequest().hasRole("INFRA"))
            .httpBasic(Customizer.withDefaults()).build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain api(HttpSecurity http) throws Exception {
        var roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("roles");
        roles.setAuthorityPrefix("ROLE_");
        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(roles);
        return http.csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a.requestMatchers("/actuator/health", "/actuator/health/**",
                    "/api/auth/login", "/api/auth/register", "/error").permitAll()
                .requestMatchers("/api/**", "/internal/**").authenticated()
                .anyRequest().denyAll())
            .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(converter))).build();
    }
}
