package com.superteam.intranet.controller.user;

import com.superteam.intranet.dto.user.auth.ForgotPasswordRequest;
import com.superteam.intranet.dto.user.auth.LoginRequest;
import com.superteam.intranet.dto.user.auth.LoginResponse;
import com.superteam.intranet.dto.user.auth.ResetPasswordRequest;
import com.superteam.intranet.dto.user.auth.ValidateTokenRequest;

import com.superteam.intranet.service.user.AuthService;
import com.superteam.intranet.service.user.PasswordResetService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins="http://localhost:5173")
public class AuthController {

    private final AuthService authService;
    private final PasswordResetService passwordResetService;

    public AuthController(AuthService authService, PasswordResetService passwordResetService) {
        this.authService = authService;
        this.passwordResetService = passwordResetService;
    }
    // Loggar in och returnerar en autentiseringstoken.
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }
    // Loggar ut den aktuella användaren.
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent().build();
    }
    // Begär en återställning av lösenordet för e-postadressen.
    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        passwordResetService.requestReset(request.email());
        return ResponseEntity.noContent().build();
    }
    // Återställer lösenordet med en giltig återställningstoken.
    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordResetService.resetPassword(request.token(), request.newPassword());
        return ResponseEntity.noContent().build();
    }
    // Kontrollerar om återställningstoken fortfarande är giltig.
    @PostMapping("/validate-reset-token")
    public ResponseEntity<Void> validateResetToken(@Valid @RequestBody ValidateTokenRequest request) {
        passwordResetService.validateToken(request.token());
        return ResponseEntity.noContent().build();
    }
}