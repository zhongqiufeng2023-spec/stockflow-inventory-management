package com.elec5619.stockflow.service;

import com.elec5619.stockflow.dto.LoginReq;
import com.elec5619.stockflow.dto.RegisterReq;
import com.elec5619.stockflow.dto.TokenResp;
import com.elec5619.stockflow.dto.UserResp;

public interface UserService {
    UserResp register(RegisterReq req);
    TokenResp login(LoginReq req);
}
