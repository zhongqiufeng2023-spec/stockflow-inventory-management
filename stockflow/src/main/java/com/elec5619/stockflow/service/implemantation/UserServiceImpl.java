package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.*;
import com.elec5619.stockflow.entity.User;
import com.elec5619.stockflow.repository.UserRepository;
import com.elec5619.stockflow.service.UserService;
import com.elec5619.stockflow.service.JwtTokenService;
import com.elec5619.stockflow.service.TenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
        if (userRepo.existsByEmail(email)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        var u = new User();
        u.setName(req.name());
        u.setEmail(email);
        u.setHashedPassword(encoder.encode(req.password()));
        var saved = userRepo.save(u);
        tenantService.createOne(u.getId(), new TenantReq("default tenant", "default tenant"));
        return new UserResp(saved.getId(), saved.getName(), saved.getEmail());
    }

    @Override
    public TokenResp login(LoginReq req) {
        var user = userRepo.findByEmail(req.email().toLowerCase())
                .filter(x -> encoder.matches(req.password(), x.getHashedPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "bad credentials"));
        return new TokenResp(tokens.generate(user), new UserResp(user.getId(), user.getName(), user.getEmail()));
    }
}

