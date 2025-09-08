package com.elec5619.stockflow.service;

import com.elec5619.stockflow.dto.LoginReq;
import com.elec5619.stockflow.dto.RegisterReq;
import com.elec5619.stockflow.dto.TokenResponse;
import com.elec5619.stockflow.dto.UserResponse;

public interface AuthService {
    UserResponse register(RegisterReq req);
    TokenResponse login(LoginReq req);
}
