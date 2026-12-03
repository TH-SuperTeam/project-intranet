package com.superteam.intranet.security;

import com.superteam.intranet.model.user.User;
import com.superteam.intranet.model.user.AccessRole;
import com.superteam.intranet.model.user.UserType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtServiceTest {

    private static final String TEST_SECRET =
            Base64.getEncoder().encodeToString(new byte[32]);

    private JwtService jwtService;
    private User user;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(TEST_SECRET, 60_000);

        user = mock(User.class);

        when(user.getId()).thenReturn(1L);
        when(user.getAccessRole()).thenReturn(AccessRole.USER);
        when(user.getUserType()).thenReturn(UserType.STUDENT);
    }

    @Test
    void generatedTokenShouldBeValid() {
        String token = jwtService.generateToken(user);

        assertTrue(jwtService.isTokenValid(token));
    }

    @Test
    void tokenShouldContainCorrectUserId() {
        String token = jwtService.generateToken(user);

        assertEquals("1", jwtService.extractUserId(token));
    }

    @Test
    void malformedTokenShouldBeInvalid() {
        assertFalse(jwtService.isTokenValid("invalid-token"));
    }

    @Test
    void expiredTokenShouldBeInvalid() {
        JwtService expiredJwtService =
                new JwtService(TEST_SECRET, -60_000);

        String token = expiredJwtService.generateToken(user);

        assertFalse(jwtService.isTokenValid(token));
    }

    @Test
    void tokenSignedWithDifferentSecretShouldBeInvalid() {
        byte[] otherKey = new byte[32];
        otherKey[0] = 1;

        String otherSecret =
                Base64.getEncoder().encodeToString(otherKey);

        JwtService otherJwtService =
                new JwtService(otherSecret, 60_000);

        String token = otherJwtService.generateToken(user);

        assertFalse(jwtService.isTokenValid(token));
    }
}