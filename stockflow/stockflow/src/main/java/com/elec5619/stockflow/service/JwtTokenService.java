package com.elec5619.stockflow.service;

import com.elec5619.stockflow.dto.TenantNameToken;
import com.elec5619.stockflow.dto.TenantRoleResp;
import com.elec5619.stockflow.entity.User;
import com.elec5619.stockflow.entity.type.Role;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Component
public class JwtTokenService {

    @Value("${app.jwt.secret}") private String secret;   // 建议长度≥32字节（HS256）
    @Value("${app.jwt.ttl-ms}") private long ttlMs;

    private SecretKey key() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public List<TenantNameToken> generate(User u, List<TenantRoleResp> items) {
        Objects.requireNonNull(u, "user");
        Objects.requireNonNull(items, "items");

        Instant now = Instant.now();
        Date iat = Date.from(now);
        Date exp = Date.from(now.plusMillis(ttlMs));

        List<TenantNameToken> result = new ArrayList<>(items.size());

        int i = 0;
        for (TenantRoleResp it : items) {
            Objects.requireNonNull(it, "items[" + i + "]");
            Long tid = Objects.requireNonNull(it.tenantId(), "tenantId[" + i + "]");
            String tName = Objects.requireNonNull(it.tenantName(), "tenantName[" + i + "]");
            Role role = Objects.requireNonNull(it.role(), "role[" + i + "]");

            String token = Jwts.builder()
                    .subject(u.getId().toString())
                    .claim("tid", tid)
                    .claim("role", role.name())
                    .issuedAt(iat)
                    .expiration(exp)
                    .signWith(key())
                    .compact();

            result.add(new TenantNameToken(tName, token));
            i++;
        }
        return result;
    }

    public Long getUserId(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return Long.valueOf(claims.getSubject());
    }

    public Claims parse(String token) throws JwtException {
        return Jwts.parser()
                .verifyWith(key())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
