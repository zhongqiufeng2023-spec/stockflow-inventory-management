package com.elec5619.stockflow.dto;

import jakarta.validation.constraints.*;

public record UserResponse(Long id, String name, String email) {}
