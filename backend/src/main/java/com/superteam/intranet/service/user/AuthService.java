package com.superteam.intranet.service.user;

import com.superteam.intranet.dto.user.auth.LoginRequest;
import com.superteam.intranet.dto.user.auth.LoginResponse;
import com.superteam.intranet.model.user.User;
import com.superteam.intranet.repository.user.UserRepository;
import com.superteam.intranet.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {

        // Hitta användaren via e-postadress.
        User user = userRepository
                .findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(this::invalidCredentials);

        // Kontrollera lösenordet innan kontostatusen kontrolleras.
        if (!passwordEncoder.matches(
                request.password(),
                user.getPasswordHash())) {
            throw invalidCredentials();
        }

        // Berätta om inaktiv status först när lösenordet är korrekt.
        if (!user.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Ditt konto är inte aktivt. Kontakta en administratör för hjälp."
            );
        }

        // Skapa JWT för användaren.
        String token = jwtService.generateToken(user);

        return new LoginResponse(token, "Bearer");
    }

    // Samma svar används för okänt konto, fel lösenord och inaktivt konto.
    private ResponseStatusException invalidCredentials() {

        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
        );
    }
}
