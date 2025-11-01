package com.elec5619.stockflow.service;

import com.elec5619.stockflow.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JwtTokenServiceTest {

    private JwtTokenService jwtTokenService;
    private User user;
    private String secret;
    private long ttlMs;

    @BeforeEach
    void setUp() {
        secret = "u5mukgqctKdtqcuy5ykyUZ29vbgIxOoMUB5J/SgvaKU=";
        ttlMs = 36000000L; // 10 hours

        jwtTokenService = new JwtTokenService();
        // Use reflection to set private fields for testing
        try {
            java.lang.reflect.Field secretField = JwtTokenService.class.getDeclaredField("secret");
            secretField.setAccessible(true);
            secretField.set(jwtTokenService, secret);

            java.lang.reflect.Field ttlField = JwtTokenService.class.getDeclaredField("ttlMs");
            ttlField.setAccessible(true);
            ttlField.set(jwtTokenService, ttlMs);

            java.lang.reflect.Field issuerField = JwtTokenService.class.getDeclaredField("issuer");
            issuerField.setAccessible(true);
            issuerField.set(jwtTokenService, "stockflow");

            // Initialize the service
            java.lang.reflect.Method initMethod = JwtTokenService.class.getDeclaredMethod("init");
            initMethod.setAccessible(true);
            initMethod.invoke(jwtTokenService);
        } catch (Exception e) {
            throw new RuntimeException("Failed to setup JwtTokenService", e);
        }

        user = new User();
        user.setId(100L);
        user.setName("Test User");
        user.setEmail("test@example.com");
    }

    @Test
    void generate_ShouldGenerateValidToken() {
        // Act
        String token = jwtTokenService.generate(user);

        // Assert
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.split("\\.").length == 3); // JWT has 3 parts
    }

    @Test
    void generate_ShouldThrowException_WhenUserIsNull() {
        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> jwtTokenService.generate(null));
    }

    @Test
    void generate_ShouldIncludeUserIdInToken() {
        // Act
        String token = jwtTokenService.generate(user);
        Long extractedUserId = jwtTokenService.getUserId(token);

        // Assert
        assertEquals(user.getId(), extractedUserId);
    }

    @Test
    void parse_ShouldParseValidToken() {
        // Arrange
        String token = jwtTokenService.generate(user);

        // Act
        Claims claims = jwtTokenService.parse(token);

        // Assert
        assertNotNull(claims);
        assertEquals(user.getId().toString(), claims.getSubject());
        assertEquals("stockflow", claims.getIssuer());
    }

    @Test
    void parse_ShouldThrowException_WhenTokenIsInvalid() {
        // Arrange
        String invalidToken = "invalid.token.here";

        // Act & Assert
        assertThrows(JwtException.class,
                () -> jwtTokenService.parse(invalidToken));
    }

    @Test
    void parse_ShouldThrowException_WhenTokenIsTampered() {
        // Arrange
        String token = jwtTokenService.generate(user);
        String[] parts = token.split("\\.");
        // replace payload with a different base64 (tamper content but keep 3 sections)
        String fakePayload = java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"sub\":\"999\"}".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        String tamperedToken = parts[0] + "." + fakePayload + "." + parts[2];

        // Act & Assert
        assertThrows(JwtException.class,
                () -> jwtTokenService.parse(tamperedToken));
    }

    @Test
    void getUserId_ShouldExtractUserIdFromToken() {
        // Arrange
        String token = jwtTokenService.generate(user);

        // Act
        Long userId = jwtTokenService.getUserId(token);

        // Assert
        assertNotNull(userId);
        assertEquals(user.getId(), userId);
    }

    @Test
    void generate_ShouldIncludeExpiration() {
        // Act
        String token = jwtTokenService.generate(user);
        Claims claims = jwtTokenService.parse(token);

        // Assert
        assertNotNull(claims.getExpiration());
        assertTrue(claims.getExpiration().getTime() > System.currentTimeMillis());
    }

    @Test
    void generate_ShouldIncludeIssuedAt() {
        // Act
        String token = jwtTokenService.generate(user);
        Claims claims = jwtTokenService.parse(token);

        // Assert
        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getNotBefore());
    }

    @Test
    void generate_ShouldIncludeJti() {
        // Act
        String token = jwtTokenService.generate(user);
        Claims claims = jwtTokenService.parse(token);

        // Assert
        assertNotNull(claims.getId());
    }

    @Test
    void generate_ShouldGenerateDifferentTokens_ForSameUser() {
        // Act
        String token1 = jwtTokenService.generate(user);
        String token2 = jwtTokenService.generate(user);

        // Assert
        assertNotEquals(token1, token2); // Different JTI should make tokens different
    }
}

