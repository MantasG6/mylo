package io.github.mantasg6.mylo.core.database;

import java.util.Map;
import java.util.UUID;

import org.hibernate.cfg.MultiTenancySettings;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.stereotype.Component;
import org.springframework.security.core.context.SecurityContextHolder;

import io.github.mantasg6.mylo.core.security.CurrentUser;

/**
 * Scopes all data to the signed-in User.
 * Every entity's {@code userId} is a Hibernate {@link org.hibernate.annotations.TenantId}, so Hibernate
 * sets it on insert and adds {@code user_id = ?} to every query, including loads by id:
 * another User's rows are simply not found.
 * <p>
 * Code that runs outside the security filters, with no authentication at all (startup, tests' setup),
 * runs as {@link #SYSTEM}, which sees all rows. Anything else without a signed-in User, such as an
 * anonymous web request, sees none.
 *
 */
@Component
public class UserTenantResolver implements CurrentTenantIdentifierResolver<UUID>, HibernatePropertiesCustomizer {

    /** Root tenant: not filtered. */
    public static final UUID SYSTEM = new UUID(0, 0);

    /** Matches no rows. */
    static final UUID NOBODY = new UUID(0, 1);

    @Override
    public UUID resolveCurrentTenantIdentifier() {
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            return SYSTEM;
        }
        return CurrentUser.id().orElse(NOBODY);
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return false;
    }

    @Override
    public boolean isRoot(UUID tenantId) {
        return SYSTEM.equals(tenantId);
    }

    @Override
    public void customize(Map<String, Object> hibernateProperties) {
        hibernateProperties.put(MultiTenancySettings.MULTI_TENANT_IDENTIFIER_RESOLVER, this);
    }
}
