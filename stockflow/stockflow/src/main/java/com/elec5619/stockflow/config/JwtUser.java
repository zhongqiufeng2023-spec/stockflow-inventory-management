package com.elec5619.stockflow.config;

public record JwtUser(Long userId, Long tenantId, String role) {}
