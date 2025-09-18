package com.elec5619.stockflow.dto;

import com.elec5619.stockflow.entity.type.Role;

public record AccessReq(Long id, String email, Role role) {}
