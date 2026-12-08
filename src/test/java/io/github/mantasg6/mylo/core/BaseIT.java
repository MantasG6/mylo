package io.github.mantasg6.mylo.core;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

import io.github.mantasg6.mylo.core.security.UserService;

/**
 * Base for integration tests against Postgres and the full application.
 * Access tokens are not checked against Auth0: the bearer token is taken as the subject of the signed-in
 * identity, so {@code Authorization: Bearer alice} signs in as Alice.
 *
 */
@SpringBootTest
@Import(BaseIT.TestTokens.class)
@AutoConfigureMockMvc
@Testcontainers
public class BaseIT {

    protected static final String ISSUER = "https://test.mylo.invalid/";

    @SuppressWarnings("resource")
	@ServiceConnection
    protected static final PostgreSQLContainer<?> container = 
            new PostgreSQLContainer<>("postgres:15").withDatabaseName("mylo");

    static {
        container.start();
    }

    @Autowired
    protected UserService userService;

    @TestConfiguration
    static class TestTokens {

        /** Replaces the Auth0 decoder: any token is valid, and is the subject. */
        @Bean
        JwtDecoder jwtDecoder() {
            return BaseIT::token;
        }
    }

    private static Jwt token(String subject) {
        return Jwt.withTokenValue(subject).header("alg", "none").issuer(ISSUER).subject(subject).build();
    }

    /**
     * {@code Authorization} header value that signs in as the given identity.
     */
    protected static String bearer(String subject) {
        return "Bearer " + subject;
    }

    /**
     * Run code outside a request as the given identity, e.g. to set up data owned by them.
     */
    protected <T> T as(String subject, Supplier<T> action) {
        UUID userId = userService.resolve(ISSUER, subject);
        Jwt jwt = token(subject);
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new JwtAuthenticationToken(jwt, List.of(), userId.toString()));
        SecurityContextHolder.setContext(context);
        try {
            return action.get();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    protected void as(String subject, Runnable action) {
        as(subject, () -> {
            action.run();
            return null;
        });
    }
}
