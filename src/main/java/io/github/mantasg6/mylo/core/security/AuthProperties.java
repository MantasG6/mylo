package io.github.mantasg6.mylo.core.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Auth0 settings the web UI needs to sign people in.
 *
 * @param domain Auth0 tenant domain, e.g. {@code mylo.eu.auth0.com}.
 * @param clientId Client ID of the Auth0 single page application.
 * @param audience Identifier of the Auth0 API that access tokens are issued for.
 */
@ConfigurationProperties("mylo.auth")
public record AuthProperties(String domain, String clientId, String audience) {}
