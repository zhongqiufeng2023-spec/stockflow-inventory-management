package com.elec5619.stockflow.config;

import com.elec5619.stockflow.entity.type.Role;
import com.elec5619.stockflow.service.AccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component("accessGuard")
@RequiredArgsConstructor
public class AccessGuard {
    private final AccessService accessService;

    private static final EnumMap<Role, Integer> ROLE_RANK = new EnumMap<>(Role.class);
    static {
        ROLE_RANK.put(Role.MEMBER, 1);
        ROLE_RANK.put(Role.ADMIN, 2);
        ROLE_RANK.put(Role.OWNER, 3);
    }

    public boolean hasExactRole(Long tenantId, Role requiredRole) {
        Long currentUserId = requireCurrentUserId();
        Role actualRole = accessService.getRole(currentUserId, tenantId);
        log.info("hasExactRole? uid={}, tenantId={}, actual={}, required={}", currentUserId, tenantId, actualRole, requiredRole);
        return actualRole == requiredRole;
    }

    public boolean hasAtLeastRole(Long tenantId, Role minimumRole) {
        Long currentUserId = requireCurrentUserId();
        Role actualRole = accessService.getRole(currentUserId, tenantId);
        return rank(actualRole) >= rank(minimumRole);
    }

    public boolean hasAnyRole(Long tenantId, Role... acceptableRoles) {
        Long currentUserId = requireCurrentUserId();
        Role actualRole = accessService.getRole(currentUserId, tenantId);
        for (Role role : acceptableRoles) {
            if (actualRole == role) return true;
        }
        return false;
    }

    private Long requireCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext() != null
                ? SecurityContextHolder.getContext().getAuthentication()
                : null;

        if (authentication == null
                || authentication instanceof AnonymousAuthenticationToken
                || !authentication.isAuthenticated()) {
            throw new AuthenticationCredentialsNotFoundException("Unauthenticated");
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof Long l) {
            return l;
        }
        if (principal instanceof String s) {
            try {
                return Long.valueOf(s);
            } catch (NumberFormatException ex) {
                throw new AuthenticationCredentialsNotFoundException("Invalid principal String: " + s);
            }
        }

        throw new AuthenticationCredentialsNotFoundException(
                "Unsupported principal type: " + principal.getClass().getName());
    }

    private static int rank(Role role) {
        return ROLE_RANK.getOrDefault(role, 0);
    }
}
