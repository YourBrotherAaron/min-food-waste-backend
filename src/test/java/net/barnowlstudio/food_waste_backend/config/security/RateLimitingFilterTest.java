package net.barnowlstudio.food_waste_backend.config.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class RateLimitingFilterTest {
    private final RateLimitingFilter filter = new RateLimitingFilter();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(filter, "enabled", true);
    }

    @Test
    void forgotPassword_ShouldBeLimitedPerIp_WithoutBlockingLogin() throws Exception {
        for (int i = 0; i < 3; i++) {
            assertEquals(200, post("/api/auth/forgot-password", "10.0.0.1"));
        }

        assertEquals(429, post("/api/auth/forgot-password", "10.0.0.1"));
        assertEquals(200, post("/api/auth/forgot-password", "10.0.0.2"));
        assertEquals(200, post("/api/auth/login", "10.0.0.1"));
    }

    private int post(String path, String ip) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", path);
        request.setRemoteAddr(ip);
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, new MockFilterChain());
        return response.getStatus();
    }
}
