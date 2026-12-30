package io.github.mantasg6.mylo.core.web;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Lets web pages served from other origins call the API, e.g. the Expo web app during development.
 * Off unless {@code mylo.cors.allowed-origins} lists at least one origin.
 *
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private static final long MAX_AGE_SECONDS = 3600;

    private final List<String> allowedOrigins;

    /**
     * Create the configuration.
     *
     * @param allowedOrigins Exact origins that may call the API; empty to allow none.
     * @throws IllegalArgumentException if the list contains the {@code *} wildcard.
     */
    public CorsConfig(@Value("${mylo.cors.allowed-origins}") List<String> allowedOrigins) {
        if (allowedOrigins.contains(CorsConfiguration.ALL)) {
            throw new IllegalArgumentException("mylo.cors.allowed-origins must list exact origins, not *");
        }
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // a mapping without origins would make Spring answer every cross-origin request with 403
        if (allowedOrigins.isEmpty()) {
            return;
        }

        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins.toArray(String[]::new))
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE")
                .allowedHeaders(HttpHeaders.CONTENT_TYPE, HttpHeaders.AUTHORIZATION)
                .allowCredentials(false)
                .maxAge(MAX_AGE_SECONDS);
    }
}
