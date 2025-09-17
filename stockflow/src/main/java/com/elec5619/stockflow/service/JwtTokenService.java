package com.elec5619.stockflow.service;

import com.elec5619.stockflow.entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.*;


@Component
public class JwtTokenService {

    @Value("${app.jwt.secret}") private String secret;
    @Value("${app.jwt.issuer:stockflow}") private String issuer;
    @Value("${app.jwt.ttl-ms}") private long ttlMs;

    private SecretKey secretKey;
    private JwtParser parser;

    @PostConstruct
    void init() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        this.parser = Jwts.parser()
                .verifyWith(secretKey)
                .clockSkewSeconds(90)
                .requireIssuer(issuer)
                .build();
    }

    public String generate(User u) {
        Objects.requireNonNull(u, "user");
        if (ttlMs <= 0) throw new IllegalArgumentException("ttlMs must be > 0");

        Instant now = Instant.now();
        return Jwts.builder()
                .subject(u.getId().toString())
                .issuer(issuer)
                .issuedAt(Date.from(now))
                .notBefore(Date.from(now))
                .expiration(Date.from(now.plusMillis(ttlMs)))
                .id(UUID.randomUUID().toString())
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }


    public Long getUserId(String token) {
        Claims claims = parse(token);
        return Long.valueOf(claims.getSubject());
    }

    public Claims parse(String token) throws JwtException {
        return parser.parseSignedClaims(token).getPayload();
    }
}
