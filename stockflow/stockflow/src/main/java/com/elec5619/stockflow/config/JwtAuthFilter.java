package com.elec5619.stockflow.config;

import com.elec5619.stockflow.service.JwtTokenService;
import com.elec5619.stockflow.tool.TenantContext;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtTokenService tokens;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest req) {
        String p = req.getServletPath();
        return p.startsWith("/api/auth/") || "/actuator/health".equals(p);
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest req,
            @NonNull HttpServletResponse res,
            @NonNull FilterChain chain) throws ServletException, IOException {

        try {
            if (SecurityContextHolder.getContext().getAuthentication() == null) {
                String auth = req.getHeader("Authorization");
                if (auth != null && auth.startsWith("Bearer ")) {
                    String raw = auth.substring(7);
                    try {
                        var claims = tokens.parse(raw);
                        Long uid = Long.valueOf(claims.getSubject());
                        Number tidNum = claims.get("tid", Number.class);
                        String role = claims.get("role", String.class);
                        if (tidNum != null && role != null) {
                            Long tid = tidNum.longValue();

                            var principal = new JwtUser(uid, tid, role);
                            var auths = List.of(new SimpleGrantedAuthority("ROLE_" + role));
                            var token = new UsernamePasswordAuthenticationToken(principal, null, auths);
                            token.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
                            SecurityContextHolder.getContext().setAuthentication(token);

                            TenantContext.set(String.valueOf(tid));

                        }
                    } catch (io.jsonwebtoken.JwtException | IllegalArgumentException e) {
                        res.setStatus(401); return;
                    }
                }
            }
            chain.doFilter(req, res);
        } finally {
            TenantContext.clear();
        }
    }
}



