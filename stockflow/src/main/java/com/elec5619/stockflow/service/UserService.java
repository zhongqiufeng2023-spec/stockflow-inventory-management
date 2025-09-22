package com.elec5619.stockflow.service;

import com.elec5619.stockflow.dto.LoginReq;
import com.elec5619.stockflow.dto.RegisterReq;
import com.elec5619.stockflow.dto.UserResp;
import com.elec5619.stockflow.entity.User;

public interface UserService {
    UserResp register(RegisterReq req);
    User login(LoginReq req);
}
