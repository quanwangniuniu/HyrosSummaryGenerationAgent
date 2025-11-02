package com.adsummarybeast.adsummarybeast.security;

import java.util.Objects;

/**
 * Lightweight holder for authenticated tenant context.
 */
public final class TenantContext {

    private final Long organizationId;
    private final Long userId;
    private final String email;

    public TenantContext(Long organizationId, Long userId, String email) {
        this.organizationId = Objects.requireNonNull(organizationId, "organizationId must not be null");
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.email = Objects.requireNonNull(email, "email must not be null");
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public Long getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }
}
