package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.LoginReq;
import com.elec5619.stockflow.dto.RegisterReq;
import com.elec5619.stockflow.dto.TenantReq;
import com.elec5619.stockflow.dto.TenantResp;
import com.elec5619.stockflow.dto.UserResp;
import com.elec5619.stockflow.entity.User;
import com.elec5619.stockflow.error.BadCredentialsException;
import com.elec5619.stockflow.error.EmailExistsException;
import com.elec5619.stockflow.repository.UserRepository;
import com.elec5619.stockflow.service.TenantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepo;

    @Mock
    private PasswordEncoder encoder;

    @Mock
    private TenantService tenantService;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;
    private String email;
    private String password;

    @BeforeEach
    void setUp() {
        email = "test@example.com";
        password = "password123";
        user = new User();
        user.setId(1L);
        user.setName("Test User");
        user.setEmail(email);
        user.setHashedPassword("$2a$10$encodedPasswordHash");
    }

    @Test
    void register_ShouldCreateUser_WhenEmailDoesNotExist() {
        // Arrange
        RegisterReq req = new RegisterReq("Test User", email, password);
        when(userRepo.existsByEmail(email.toLowerCase())).thenReturn(false);
        when(encoder.encode(password)).thenReturn("$2a$10$encodedPasswordHash");
        when(userRepo.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(1L);
            return u;
        });
        when(tenantService.createOne(eq(1L), any(TenantReq.class)))
                .thenReturn(new TenantResp(1L, "default", "default tenant"));

        // Act
        UserResp result = userService.register(req);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Test User", result.name());
        assertEquals(email.toLowerCase(), result.email());
        verify(userRepo).existsByEmail(email.toLowerCase());
        verify(userRepo).save(any(User.class));
        verify(tenantService).createOne(eq(1L), any(TenantReq.class));
    }

    @Test
    void register_ShouldThrowException_WhenEmailAlreadyExists() {
        // Arrange
        RegisterReq req = new RegisterReq("Test User", email, password);
        when(userRepo.existsByEmail(email.toLowerCase())).thenReturn(true);

        // Act & Assert
        EmailExistsException exception = assertThrows(EmailExistsException.class,
                () -> userService.register(req));
        assertTrue(exception.getMessage().contains(email.toLowerCase()));
        verify(userRepo, never()).save(any(User.class));
    }

    @Test
    void register_ShouldNormalizeEmailToLowerCase() {
        // Arrange
        String upperCaseEmail = "TEST@EXAMPLE.COM";
        RegisterReq req = new RegisterReq("Test User", upperCaseEmail, password);
        when(userRepo.existsByEmail(email.toLowerCase())).thenReturn(false);
        when(encoder.encode(password)).thenReturn("$2a$10$encodedPasswordHash");
        when(userRepo.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(1L);
            return u;
        });
        when(tenantService.createOne(eq(1L), any(TenantReq.class)))
                .thenReturn(new TenantResp(1L, "default", "default tenant"));

        // Act
        UserResp result = userService.register(req);

        // Assert
        assertEquals(email.toLowerCase(), result.email());
        verify(userRepo).existsByEmail(email.toLowerCase());
        verify(userRepo).save(argThat(u -> u.getEmail().equals(email.toLowerCase())));
    }

    @Test
    void login_ShouldReturnUser_WhenCredentialsAreValid() {
        // Arrange
        LoginReq req = new LoginReq(email, password);
        when(userRepo.findByEmail(email.toLowerCase())).thenReturn(Optional.of(user));
        when(encoder.matches(password, user.getHashedPassword())).thenReturn(true);

        // Act
        User result = userService.login(req);

        // Assert
        assertNotNull(result);
        assertEquals(email, result.getEmail());
        verify(userRepo).findByEmail(email.toLowerCase());
        verify(encoder).matches(password, user.getHashedPassword());
    }

    @Test
    void login_ShouldThrowException_WhenUserNotFound() {
        // Arrange
        LoginReq req = new LoginReq(email, password);
        when(userRepo.findByEmail(email.toLowerCase())).thenReturn(Optional.empty());

        // Act & Assert
        BadCredentialsException exception = assertThrows(BadCredentialsException.class,
                () -> userService.login(req));
        assertNotNull(exception);
        verify(encoder, never()).matches(anyString(), anyString());
    }

    @Test
    void login_ShouldThrowException_WhenPasswordDoesNotMatch() {
        // Arrange
        LoginReq req = new LoginReq(email, "wrongPassword");
        when(userRepo.findByEmail(email.toLowerCase())).thenReturn(Optional.of(user));
        when(encoder.matches("wrongPassword", user.getHashedPassword())).thenReturn(false);

        // Act & Assert
        BadCredentialsException exception = assertThrows(BadCredentialsException.class,
                () -> userService.login(req));
        assertNotNull(exception);
        verify(encoder).matches("wrongPassword", user.getHashedPassword());
    }

    @Test
    void login_ShouldNormalizeEmailToLowerCase() {
        // Arrange
        String upperCaseEmail = "TEST@EXAMPLE.COM";
        LoginReq req = new LoginReq(upperCaseEmail, password);
        when(userRepo.findByEmail(email.toLowerCase())).thenReturn(Optional.of(user));
        when(encoder.matches(password, user.getHashedPassword())).thenReturn(true);

        // Act
        User result = userService.login(req);

        // Assert
        assertNotNull(result);
        verify(userRepo).findByEmail(email.toLowerCase());
    }

    @Test
    void register_ShouldEncodePassword() {
        // Arrange
        RegisterReq req = new RegisterReq("Test User", email, password);
        String encodedPassword = "$2a$10$encodedPasswordHash";
        when(userRepo.existsByEmail(email.toLowerCase())).thenReturn(false);
        when(encoder.encode(password)).thenReturn(encodedPassword);
        when(userRepo.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(1L);
            return u;
        });
        when(tenantService.createOne(eq(1L), any(TenantReq.class)))
                .thenReturn(new TenantResp(1L, "default", "default tenant"));

        // Act
        userService.register(req);

        // Assert
        verify(encoder).encode(password);
        verify(userRepo).save(argThat(u -> u.getHashedPassword().equals(encodedPassword)));
    }

    @Test
    void login_ShouldHandleEmptyOptional() {
        // Arrange
        LoginReq req = new LoginReq(email, password);
        when(userRepo.findByEmail(email.toLowerCase())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(BadCredentialsException.class,
                () -> userService.login(req));
        verify(encoder, never()).matches(anyString(), anyString());
    }
}

