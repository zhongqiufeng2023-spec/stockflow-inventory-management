package com.elec5619.stockflow.config;

import com.elec5619.stockflow.entity.User;
import com.elec5619.stockflow.repository.UserRepository;
import com.elec5619.stockflow.service.JwtTokenService;
import com.elec5619.stockflow.tool.TenantContext;
import io.jsonwebtoken.JwtException;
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
    private final UserRepository userRepo;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest req,
                                    @NonNull HttpServletResponse res,
                                    @NonNull FilterChain chain)
            throws ServletException, IOException {
        try {
            String auth = req.getHeader("Authorization");
            if (auth != null && auth.startsWith("Bearer ")) {
                var claims = tokens.parse(auth.substring(7));
                Long uid = Long.valueOf(claims.getSubject());
                Long tid = claims.get("tid", Number.class).longValue();
                String role = claims.get("role", String.class);

                TenantContext.set(String.valueOf(tid));

                var user = userRepo.findById(uid).orElse(null);
                if (user != null) {
                    var auths = List.of(new SimpleGrantedAuthority("ROLE_" + role));
                    var token = new UsernamePasswordAuthenticationToken(user, null, auths);
                    token.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
                    SecurityContextHolder.getContext().setAuthentication(token);
                }
            }
            chain.doFilter(req, res);
        } finally {
            TenantContext.clear();
        }
    }
}

