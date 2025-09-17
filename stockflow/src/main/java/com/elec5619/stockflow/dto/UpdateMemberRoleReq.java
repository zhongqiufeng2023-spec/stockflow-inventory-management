package com.elec5619.stockflow.dto;

import com.elec5619.stockflow.entity.type.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateMemberRoleReq(
        @NotBlank @Email String email,
        @NotNull Role newRole
) {}
