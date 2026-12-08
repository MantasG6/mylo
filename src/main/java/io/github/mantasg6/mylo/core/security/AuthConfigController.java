package io.github.mantasg6.mylo.core.security;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/**
 * Tells the web UI how to sign people in, so one build works with any Auth0 tenant.
 *
 */
@Tag(name = "Auth", description = "How clients sign in.")
@RestController
@RequiredArgsConstructor
public class AuthConfigController {

    public static final String AUTH_CONFIG_API = "/api/auth/config";

    private final AuthProperties properties;

    /**
     * Get the Auth0 settings to sign in with. Needs no access token.
     *
     * @return Auth0 domain, client ID and API audience.
     */
    @SecurityRequirements
    @GetMapping(AUTH_CONFIG_API)
    public AuthProperties getAuthConfig() {
        return properties;
    }
}
