package com.elec5619.stockflow.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateTenantReq(
        @NotBlank String name,
        String description
) {}