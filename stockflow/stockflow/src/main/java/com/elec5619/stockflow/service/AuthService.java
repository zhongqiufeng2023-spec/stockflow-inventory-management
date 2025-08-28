package com.elec5619.stockflow.service;

import com.elec5619.stockflow.dto.LoginRequest;
import com.elec5619.stockflow.dto.RegisterRequest;
import com.elec5619.stockflow.dto.TokenResponse;
import com.elec5619.stockflow.dto.UserResponse;

public interface AuthService {
    UserResponse register(RegisterRequest req);
    TokenResponse login(LoginRequest req);
}
