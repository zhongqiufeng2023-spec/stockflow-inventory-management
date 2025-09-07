package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.LoginReq;
import com.elec5619.stockflow.dto.RegisterReq;
import com.elec5619.stockflow.dto.TokenResponse;
import com.elec5619.stockflow.dto.UserResponse;
import com.elec5619.stockflow.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService auth;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterReq req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auth.register(req));
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginReq req) {
        return ResponseEntity.ok(auth.login(req));
    }
}
