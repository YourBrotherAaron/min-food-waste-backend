package net.barnowlstudio.food_waste_backend.config.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    private static final String SECRET = "this-is-a-test-secret-key-that-is-long-enough-123456";

    private final JwtService jwtService = new JwtService(properties(SECRET, Duration.ofMinutes(15)));

    static JwtProperties properties(String secret, Duration accessTokenLifetime) {
        return new JwtProperties(secret, accessTokenLifetime, Duration.ofDays(14), Duration.ofDays(90),
                Duration.ofSeconds(10), Duration.ofDays(14), true);
    }

    @Test
    void parseUserId_ShouldReturnTheUserTheTokenWasMadeFor() {
        assertEquals(Optional.of(42L), jwtService.parseUserId(jwtService.generateAccessToken(42L)));
    }

    @Test
    void parseUserId_ShouldReturnEmpty_WhenTokenIsExpired() {
        JwtService expired = new JwtService(properties(SECRET, Duration.ofSeconds(-1)));

        assertTrue(jwtService.parseUserId(expired.generateAccessToken(42L)).isEmpty());
    }

    @Test
    void parseUserId_ShouldReturnEmpty_WhenTokenIsSignedWithAnotherSecret() {
        JwtService other = new JwtService(properties("another-secret-that-is-also-long-enough-123456", Duration.ofMinutes(15)));

        assertTrue(jwtService.parseUserId(other.generateAccessToken(42L)).isEmpty());
    }

    @Test
    void parseUserId_ShouldReturnEmpty_ForATokenFromBeforeRefreshTokens() {
        // Same secret, but the subject was the email and there was no issuer
        String oldToken = Jwts.builder()
                .subject("test@email.com")
                .expiration(Date.from(Instant.now().plusSeconds(3600)))
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                .compact();

        assertTrue(jwtService.parseUserId(oldToken).isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "not-a-token", "a.b.c"})
    void parseUserId_ShouldReturnEmpty_WhenTokenIsNotAJwt(String token) {
        assertTrue(jwtService.parseUserId(token).isEmpty());
    }
}
