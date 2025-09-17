package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.LoginReq;
import com.elec5619.stockflow.dto.RegisterReq;
import com.elec5619.stockflow.dto.TokenResp;
import com.elec5619.stockflow.dto.UserResp;
import com.elec5619.stockflow.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class UserController {
    private final UserService auth;

    @PostMapping("/register")
    public ResponseEntity<UserResp> register(@Valid @RequestBody RegisterReq req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auth.register(req));
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResp> login(@Valid @RequestBody LoginReq req) {
        return ResponseEntity.ok(auth.login(req));
    }

}
