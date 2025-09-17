package com.elec5619.stockflow.tool;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CurrentTenantResolver implements CurrentTenantIdentifierResolver<String> {
    @Override public String resolveCurrentTenantIdentifier() {
        return Optional.ofNullable(TenantContext.get()).orElse("public");
    }
    @Override public boolean validateExistingCurrentSessions() { return true; }
}

