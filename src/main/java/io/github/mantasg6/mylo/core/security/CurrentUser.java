package io.github.mantasg6.mylo.core.security;

import java.util.Optional;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

/**
 * The User making the current request.
 *
 */
public final class CurrentUser {

    private CurrentUser() {}

    /**
     * Local id of the signed-in User, set by {@link LocalUserJwtConverter} as the authentication's name.
     *
     * @return User id, or empty when nobody is signed in.
     */
    public static Optional<UUID> id() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken token && token.isAuthenticated()) {
            return Optional.of(UUID.fromString(token.getName()));
        }
        return Optional.empty();
    }
}
