package net.barnowlstudio.food_waste_backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.Exceptions.InvalidRefreshTokenException;
import net.barnowlstudio.food_waste_backend.business.AuthService;
import net.barnowlstudio.food_waste_backend.business.EmailVerificationService;
import net.barnowlstudio.food_waste_backend.business.PasswordResetService;
import net.barnowlstudio.food_waste_backend.config.security.AuthCookieFactory;
import net.barnowlstudio.food_waste_backend.domain.AuthSession;
import net.barnowlstudio.food_waste_backend.dto.request.ConfirmEmailChangeRequest;
import net.barnowlstudio.food_waste_backend.dto.request.ForgotPasswordRequest;
import net.barnowlstudio.food_waste_backend.dto.request.LoginRequest;
import net.barnowlstudio.food_waste_backend.dto.request.ResetPasswordRequest;
import net.barnowlstudio.food_waste_backend.dto.request.SignupRequest;
import net.barnowlstudio.food_waste_backend.dto.request.VerifyEmailRequest;
import net.barnowlstudio.food_waste_backend.dto.response.user.AuthResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final EmailVerificationService emailVerificationService;
    private final PasswordResetService passwordResetService;
    private final AuthCookieFactory authCookieFactory;
    private final AuthSessionResponses authSessionResponses;

    /** Always 202: the answer must not show which addresses have an account. Also used to send the email again. */
    @PostMapping("/register")
    public ResponseEntity<Void> register(@Valid @RequestBody SignupRequest request) {
        emailVerificationService.requestSignup(request.email());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/verify-email")
    public ResponseEntity<AuthResponse> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        AuthSession session = emailVerificationService.completeSignup(
                request.getToken(), request.getName(), request.getPassword());
        return authSessionResponses.signedIn(session);
    }

    // Works without being logged in: the link may be opened on another device
    @PostMapping("/confirm-email-change")
    public ResponseEntity<Void> confirmEmailChange(@Valid @RequestBody ConfirmEmailChangeRequest request) {
        emailVerificationService.confirmEmailChange(request.token());
        return ResponseEntity.noContent().build();
    }

    /** Always 202: the answer must not show which addresses have an account. Also used to send the email again. */
    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        passwordResetService.requestReset(request.email());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<AuthResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        AuthSession session = passwordResetService.resetPassword(request.getToken(), request.getPassword());
        return authSessionResponses.signedIn(session);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthSession session = authService.login(request.getEmail(), request.getPassword());
        return authSessionResponses.signedIn(session);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(name = AuthCookieFactory.REFRESH_TOKEN_NAME, required = false) String refreshToken
    ) {
        AuthSession session = authService.refresh(refreshToken)
                .orElseThrow(InvalidRefreshTokenException::new);
        return authSessionResponses.signedIn(session);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = AuthCookieFactory.REFRESH_TOKEN_NAME, required = false) String refreshToken
    ) {
        authService.logout(refreshToken);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, authCookieFactory.clearAccessCookie().toString())
                .header(HttpHeaders.SET_COOKIE, authCookieFactory.clearRefreshCookie().toString())
                .build();
    }
}
