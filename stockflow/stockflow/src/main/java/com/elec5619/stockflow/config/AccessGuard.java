package com.elec5619.stockflow.config;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;


@Component("accessGuard")
public class AccessGuard {

    private Authentication authOrThrow() {
        var ctx = SecurityContextHolder.getContext();
        var a = ctx.getAuthentication();
        if (a == null || a.getPrincipal() == null) {
            throw new AccessDeniedException("Unauthenticated");
        }
        return a;
    }

    private JwtUser principalOrThrow() {
        var a = authOrThrow();
        Object p = a.getPrincipal();
        if (!(p instanceof JwtUser me)) {
            throw new AccessDeniedException("Unsupported principal type: " + p.getClass());
        }
        return me;
    }

    public boolean hasTenant(Long tenantId) {
        if (tenantId == null) return false;
        return Objects.equals(principalOrThrow().tenantId(), tenantId);
    }

    public boolean isSelf(Long userId) {
        if (userId == null) return false;
        return Objects.equals(principalOrThrow().userId(), userId);
    }

    public boolean hasRole(String role) {
        String norm = normalizeRole(role);
        if (norm == null) return false;
        var auth = authOrThrow();
        for (GrantedAuthority ga : auth.getAuthorities()) {
            if (norm.equals(ga.getAuthority())) return true;
        }
        return false;
    }

    public boolean hasAnyRole(String... roles) {
        if (roles == null || roles.length == 0) return false;
        var normed = Arrays.stream(roles)
                .map(this::normalizeRole)
                .filter(Objects::nonNull)
                .toList();
        if (normed.isEmpty()) return false;

        var auth = authOrThrow();
        for (GrantedAuthority ga : auth.getAuthorities()) {
            if (normed.contains(ga.getAuthority())) return true;
        }
        return false;
    }

    private String normalizeRole(String role) {
        if (role == null) return null;
        String r = role.strip();
        if (r.isEmpty()) return null;
        r = r.toUpperCase(Locale.ROOT);
        return r.startsWith("ROLE_") ? r : "ROLE_" + r;
    }
}
