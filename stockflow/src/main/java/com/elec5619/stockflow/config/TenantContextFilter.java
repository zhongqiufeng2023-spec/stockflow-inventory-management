package com.elec5619.stockflow.config;

import com.elec5619.stockflow.tool.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TenantContextFilter extends OncePerRequestFilter {

    private static final Pattern P = Pattern.compile("^/(?:api/)?tenants/(\\d+)(?:/.*)?$");

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String uri = req.getRequestURI();
        Matcher m = P.matcher(uri);
        String tenant = null;
        if (m.find()) {
            tenant = m.group(1); // "1" / "2" ...
        }
        try {
            if (tenant != null) {
                TenantContext.set(tenant);
            } else {
                TenantContext.clear();
            }
            chain.doFilter(req, res);
        } finally {
            TenantContext.clear();
        }
    }
}