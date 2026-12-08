package io.github.mantasg6.mylo.core.security;

import java.util.UUID;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import lombok.RequiredArgsConstructor;

/**
 * Turns a validated access token into an authentication named by the local User id,
 * signing the User up on their first request.
 * Not a component: Converter beans would be picked up by {@code @WebMvcTest} slices.
 *
 */
@RequiredArgsConstructor
public class LocalUserJwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UserService userService;
    private final JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        UUID userId = userService.resolve(jwt.getIssuer().toString(), jwt.getSubject());
        return new JwtAuthenticationToken(jwt, authorities.convert(jwt), userId.toString());
    }
}
