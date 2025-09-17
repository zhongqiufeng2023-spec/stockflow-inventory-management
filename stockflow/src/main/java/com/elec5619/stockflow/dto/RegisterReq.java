package com.elec5619.stockflow.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegisterReq(
        @NotBlank String name,
        @Email String email,
        @NotBlank String password) {}
