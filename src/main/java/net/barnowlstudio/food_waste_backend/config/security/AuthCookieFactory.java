package net.barnowlstudio.food_waste_backend.config.security;

import net.barnowlstudio.food_waste_backend.domain.IssuedRefreshToken;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
@RequiredArgsConstructor
public class AuthCookieFactory {
    public static final String ACCESS_TOKEN_NAME = "access_token";
    public static final String REFRESH_TOKEN_NAME = "refresh_token";

    private static final String ACCESS_COOKIE_PATH = "/api";
    // The refresh token is only sent to the endpoints that need it
    private static final String REFRESH_COOKIE_PATH = "/api/auth";

    private final JwtProperties jwtProperties;

    public ResponseCookie createAccessCookie(String token) {
        return cookie(ACCESS_TOKEN_NAME, token, ACCESS_COOKIE_PATH, jwtProperties.accessTokenLifetime());
    }

    public ResponseCookie createRefreshCookie(IssuedRefreshToken token) {
        Duration timeLeft = Duration.between(Instant.now(), token.expiresAt());
        return cookie(REFRESH_TOKEN_NAME, token.rawToken(), REFRESH_COOKIE_PATH, timeLeft);
    }

    public ResponseCookie clearAccessCookie() {
        return cookie(ACCESS_TOKEN_NAME, "", ACCESS_COOKIE_PATH, Duration.ZERO);
    }

    public ResponseCookie clearRefreshCookie() {
        return cookie(REFRESH_TOKEN_NAME, "", REFRESH_COOKIE_PATH, Duration.ZERO);
    }

    private ResponseCookie cookie(String name, String value, String path, Duration maxAge) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(jwtProperties.cookieSecure())
                .sameSite("Strict")
                .path(path)
                .maxAge(maxAge)
                .build();
    }
}
