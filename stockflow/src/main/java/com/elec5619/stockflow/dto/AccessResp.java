package com.elec5619.stockflow.dto;

import com.elec5619.stockflow.entity.type.Role;

public record AccessResp(Long id, String name, String email, Role role) {}
