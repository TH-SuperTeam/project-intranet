package com.superteam.intranet.service;

import com.superteam.intranet.dto.user.auth.LoginRequest;
import com.superteam.intranet.model.user.User;
import com.superteam.intranet.model.user.UserStatus;
import com.superteam.intranet.repository.user.UserRepository;
import com.superteam.intranet.security.JwtService;
import com.superteam.intranet.service.user.AuthService;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @ParameterizedTest
    @EnumSource(
            value = UserStatus.class,
            names = "ACTIVE",
            mode = EnumSource.Mode.EXCLUDE
    )
    void inactiveUserShouldNotBeAllowedToLogin(UserStatus status) {
        User user = new User();
        user.setStatus(status);
        user.setPasswordHash("hashed-password");

        LoginRequest request = new LoginRequest(
                "test@example.com",
                "correct-password"
        );

        when(userRepository.findByEmailIgnoreCase("test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "correct-password",
                "hashed-password"
        )).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(request)
        );

        assertEquals(403, exception.getStatusCode().value());

        verifyNoInteractions(jwtService);
    }
}