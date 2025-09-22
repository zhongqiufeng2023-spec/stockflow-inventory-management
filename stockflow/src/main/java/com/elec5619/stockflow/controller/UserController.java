package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.LoginReq;
import com.elec5619.stockflow.dto.RegisterReq;
import com.elec5619.stockflow.dto.UserResp;
import com.elec5619.stockflow.service.JwtTokenService;
import com.elec5619.stockflow.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class UserController {
    private final UserService auth;
    private final JwtTokenService jwtTokenService;

    @PostMapping("/register")
    public ResponseEntity<UserResp> register(@Valid @RequestBody RegisterReq req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auth.register(req));
    }

    @PostMapping("/login")
    public ResponseEntity<UserResp> login(@Valid @RequestBody LoginReq req, HttpServletResponse res) {
        var user = auth.login(req);

        ResponseCookie cookie = ResponseCookie.from("jwt", jwtTokenService.generate(user))
                .httpOnly(true)
                .secure(false)   // 本地 http 用 false；生产 https 改 true
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofDays(7))
                .build();
        res.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        UserResp body = new UserResp(user.getId(), user.getName(), user.getEmail());
        return ResponseEntity.ok(body);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse res) {
        ResponseCookie cleared = ResponseCookie.from("jwt", "")
                .httpOnly(true).secure(false).sameSite("Lax").path("/").maxAge(0).build();
        res.addHeader(HttpHeaders.SET_COOKIE, cleared.toString());
        return ResponseEntity.noContent().build();
    }

}
