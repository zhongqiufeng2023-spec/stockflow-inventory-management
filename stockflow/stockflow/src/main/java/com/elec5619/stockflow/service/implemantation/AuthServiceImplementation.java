package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.LoginRequest;
import com.elec5619.stockflow.dto.RegisterRequest;
import com.elec5619.stockflow.dto.TokenResponse;
import com.elec5619.stockflow.dto.UserResponse;
import com.elec5619.stockflow.entity.User;
import com.elec5619.stockflow.repository.UserRepository;
import com.elec5619.stockflow.service.AuthService;
import com.elec5619.stockflow.service.JwtTokenService;
import com.elec5619.stockflow.service.TenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImplementation implements AuthService {
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final JwtTokenService tokens;
    private final TenantService tenantService;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest req) {
        String email = req.email().toLowerCase();
        if (userRepo.existsByEmail(email)) throw new IllegalStateException("email exists");
        var u = new User();
        u.setName(req.name());
        u.setEmail(email);
        u.setHashedPassword(encoder.encode(req.password()));
        var saved = userRepo.save(u);
        tenantService.createTenant(u.getName()+"'s schema","",u.getId());
        return new UserResponse(saved.getId(), saved.getName(), saved.getEmail());
    }

    @Override
    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest req) {
        var u = userRepo.findByEmail(req.email().toLowerCase())
                .filter(x -> encoder.matches(req.password(), x.getHashedPassword()))
                .orElseThrow(() -> new IllegalArgumentException("bad credentials"));
        var tenants = tenantService.listTenantRoles(u.getId());
        if (tenants.isEmpty()) throw new IllegalStateException("no tenants found");
        var default_tenant_id = tenants.get(0).tenantId();
        var default_tenant_role =  tenants.get(0).role();
        return new TokenResponse(tokens.generate(u, default_tenant_id, default_tenant_role), new UserResponse(u.getId(), u.getName(), u.getEmail()));
    }
}

