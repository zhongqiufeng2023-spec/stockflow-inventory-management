package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.LoginReq;
import com.elec5619.stockflow.dto.RegisterReq;
import com.elec5619.stockflow.dto.UserResp;
import com.elec5619.stockflow.entity.User;
import com.elec5619.stockflow.service.JwtTokenService;
import com.elec5619.stockflow.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserControllerTest {
    private UserService userService;
    private JwtTokenService jwtTokenService;
    private MockMvc mvc;
    private ObjectMapper om;

    @BeforeEach
    void setup() {
        userService = mock(UserService.class);
        jwtTokenService = mock(JwtTokenService.class);
        UserController c = new UserController(userService, jwtTokenService);
        mvc = MockMvcBuilders.standaloneSetup(c).build();
        om = new ObjectMapper();
    }

    @Test
    void register_Login_Logout_ShouldWork() throws Exception {
        RegisterReq reg = new RegisterReq("n", "a@b.com", "pwd");
        UserResp resp = new UserResp(1L, "n", "a@b.com");
        when(userService.register(any(RegisterReq.class))).thenReturn(resp);
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsString(reg)))
                .andExpect(status().isCreated());

        LoginReq loginReq = new LoginReq("a@b.com", "pwd");
        User user = new User(); user.setId(1L); user.setName("n"); user.setEmail("a@b.com");
        when(userService.login(any(LoginReq.class))).thenReturn(user);
        when(jwtTokenService.generate(user)).thenReturn("token");
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsString(loginReq)))
                .andExpect(status().isOk())
                .andExpect(header().exists("Set-Cookie"));

        mvc.perform(post("/api/auth/logout"))
                .andExpect(status().isNoContent())
                .andExpect(header().exists("Set-Cookie"));
    }
}


