package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.*;
import com.elec5619.stockflow.entity.User;
import com.elec5619.stockflow.repository.UserRepository;
import com.elec5619.stockflow.service.UserService;
import com.elec5619.stockflow.service.JwtTokenService;
import com.elec5619.stockflow.service.TenantService;
import jakarta.persistence.EntityExistsException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.elec5619.stockflow.error.DomainException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final JwtTokenService tokens;
    private final TenantService tenantService;

    @Override
    @Transactional
    public UserResp register(RegisterReq req) {
        String email = req.email().toLowerCase();
        if (userRepo.existsByEmail(email)) throw new EntityExistsException("Email already exists");
        var u = new User();
        u.setName(req.name());
        u.setEmail(email);
        u.setHashedPassword(encoder.encode(req.password()));
        var saved = userRepo.save(u);
        tenantService.createOne(u.getId(), new TenantReq("default tenant", "default tenant"));
        return new UserResp(saved.getId(), saved.getName(), saved.getEmail());
    }

    @Override
    public User login(LoginReq req) {
        return userRepo.findByEmail(req.email().toLowerCase())
                .filter(x -> encoder.matches(req.password(), x.getHashedPassword()))
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
    }
}

