package io.github.mantasg6.mylo.core.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * The API accepts Auth0 access tokens (bearer JWTs) and nothing else; the UI and API docs are public.
 * Token issuer and audience come from {@code spring.security.oauth2.resourceserver.jwt.*}.
 *
 */
@Configuration
@EnableConfigurationProperties(AuthProperties.class)
public class SecurityConfig {

    /**
     * Security rules for every request.
     *
     * @param http Builder for the filter chain.
     * @param userService Maps tokens to local Users.
     * @return The filter chain.
     * @throws Exception if the chain cannot be built.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, UserService userService) throws Exception {
        return http
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(AuthConfigController.AUTH_CONFIG_API).permitAll()
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll())
                .oauth2ResourceServer(server -> server.jwt(jwt -> jwt.jwtAuthenticationConverter(new LocalUserJwtConverter(userService))))
                // Bearer tokens only: no session or cookies, so CSRF protection is not needed.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf.disable())
                .build();
    }
}
