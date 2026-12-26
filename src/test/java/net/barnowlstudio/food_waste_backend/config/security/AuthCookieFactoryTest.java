package net.barnowlstudio.food_waste_backend.config.security;

import net.barnowlstudio.food_waste_backend.domain.IssuedRefreshToken;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseCookie;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class AuthCookieFactoryTest {
    private final AuthCookieFactory cookies = new AuthCookieFactory(
            JwtServiceTest.properties("this-is-a-test-secret-key-that-is-long-enough-123456", Duration.ofMinutes(15)));

    @Test
    void createAccessCookie_ShouldLiveAsLongAsTheToken() {
        ResponseCookie cookie = cookies.createAccessCookie("token");

        assertEquals("access_token", cookie.getName());
        assertEquals(Duration.ofMinutes(15), cookie.getMaxAge());
        assertEquals("/api", cookie.getPath());
        assertProtected(cookie);
    }

    @Test
    void createRefreshCookie_ShouldExpireWithTheToken_AndOnlyBeSentToTheAuthEndpoints() {
        ResponseCookie cookie = cookies.createRefreshCookie(
                new IssuedRefreshToken("token", Instant.now().plus(Duration.ofDays(3))));

        assertEquals("refresh_token", cookie.getName());
        assertEquals(Duration.ofDays(3).toSeconds(), cookie.getMaxAge().toSeconds(), 5);
        assertEquals("/api/auth", cookie.getPath());
        assertProtected(cookie);
    }

    @Test
    void clearCookies_ShouldUseTheSamePaths_SoTheBrowserRemovesThem() {
        assertEquals(Duration.ZERO, cookies.clearAccessCookie().getMaxAge());
        assertEquals("/api", cookies.clearAccessCookie().getPath());
        assertEquals(Duration.ZERO, cookies.clearRefreshCookie().getMaxAge());
        assertEquals("/api/auth", cookies.clearRefreshCookie().getPath());
    }

    private void assertProtected(ResponseCookie cookie) {
        assertTrue(cookie.isHttpOnly());
        assertTrue(cookie.isSecure());
        assertEquals("Strict", cookie.getSameSite());
    }
}
