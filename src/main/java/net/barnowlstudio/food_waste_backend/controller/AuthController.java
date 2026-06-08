package net.barnowlstudio.food_waste_backend.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.AuthService;
import net.barnowlstudio.food_waste_backend.dto.request.CreateUserRequest;
import net.barnowlstudio.food_waste_backend.dto.request.LoginRequest;
import net.barnowlstudio.food_waste_backend.dto.response.user.AuthResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@Validated
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @Value("${jwt.expiration}")
    private long maxAge;

    @Value("${jwt.cookie.secure}")
    private boolean cookieSecure;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody CreateUserRequest request,
            HttpServletResponse response
    ){
        AuthResponse authResponse = authService.register(
                        request.getEmail(),
                        request.getName(),
                        request.getPassword()
        );

        addJwtCookie(response, authResponse.getToken(), maxAge);

        return  ResponseEntity.ok(new AuthResponse(
                authResponse.getId(),
                authResponse.getName(),
                authResponse.getEmail(),
                null
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response
    ) {
        AuthResponse authResponse = authService.login(
                request.getEmail(), request.getPassword()
        );

        addJwtCookie(response, authResponse.getToken(), maxAge);

        return  ResponseEntity.ok(new AuthResponse(
                authResponse.getId(),
                authResponse.getName(),
                authResponse.getEmail(),
                null
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        addJwtCookie(response, "", 0);
        return ResponseEntity.ok().build();
    }

    private void addJwtCookie(HttpServletResponse response, String token, long maxAge) {
        ResponseCookie cookie = ResponseCookie.from("jwt", token)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(Duration.ofMillis(maxAge))
                .sameSite("Strict")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
