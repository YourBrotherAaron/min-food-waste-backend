package net.barnowlstudio.food_waste_backend.config.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class RateLimitingFilterTest {
    private final RateLimitingFilter filter = new RateLimitingFilter();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(filter, "enabled", true);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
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

    @Test
    void visitorsBehindNginx_ShouldHaveSeparateLimits() throws Exception {
        for (int i = 0; i < 3; i++) {
            assertEquals(200, loginThroughNginx("203.0.113.1", null));
        }

        assertEquals(429, loginThroughNginx("203.0.113.1", null));
        assertEquals(200, loginThroughNginx("203.0.113.2", null));
    }

    @Test
    void madeUpForwardedFor_ShouldNotGiveANewLimit() throws Exception {
        for (int i = 0; i < 3; i++) {
            assertEquals(200, loginThroughNginx("203.0.113.1", "198.51.100." + i));
        }

        assertEquals(429, loginThroughNginx("203.0.113.1", "198.51.100.9"));
    }

    @Test
    void ipv6AddressesInTheSameNetwork_ShouldShareALimit() throws Exception {
        for (int i = 1; i <= 3; i++) {
            assertEquals(200, loginThroughNginx("2001:db8:0:1::" + i, null));
        }

        assertEquals(429, loginThroughNginx("2001:db8:0:1:ffff::9", null));
        assertEquals(200, loginThroughNginx("2001:db8:0:2::1", null));
    }

    @ParameterizedTest
    @CsvSource({
            "POST,  /api/auth/login,             /api/auth/%6Cogin,             3",
            "POST,  /api/auth/register,          /api/auth/%72egister,          3",
            "POST,  /api/auth/forgot-password,   /api/auth/%66orgot-password,   3",
            "PATCH, /api/users/me/update,        /api/users/me/%75pdate,        10",
            "POST,  /api/users/me/delete,        /api/users/me/%64elete,        5",
            "GET,   /api/recipes/search,         /api/recipes/%73earch,         20",
            "GET,   /api/recipes/load-recipes,   /api/recipes/%6Coad-recipes,   5"
    })
    void encodedPath_ShouldCountForTheSameLimit(String method, String path, String encoded, int limit) throws Exception {
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("1", null, "USER"));

        for (int i = 0; i < limit; i++) {
            assertEquals(200, send(request(method, path, path)));
        }

        assertEquals(429, send(request(method, encoded, path)));
    }

    @ParameterizedTest
    @CsvSource({
            "/api/recipes/search,       20",
            "/api/recipes/load-recipes, 5"
    })
    void head_ShouldCountForTheSameLimitAsGet(String path, int limit) throws Exception {
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("1", null, "USER"));

        for (int i = 0; i < limit; i++) {
            assertEquals(200, send(request("HEAD", path, path)));
        }

        assertEquals(429, send(request("HEAD", path, path)));
        assertEquals(429, send(request("GET", path, path)));
    }

    private int post(String path, String ip) throws Exception {
        MockHttpServletRequest request = request("POST", path, path);
        request.setRemoteAddr(ip);
        return send(request);
    }

    private int loginThroughNginx(String visitorIp, String forwardedFor) throws Exception {
        MockHttpServletRequest request = request("POST", "/api/auth/login", "/api/auth/login");
        request.setRemoteAddr("172.18.0.5");
        request.addHeader("X-Real-IP", visitorIp);
        if (forwardedFor != null) {
            request.addHeader("X-Forwarded-For", forwardedFor);
        }
        return send(request);
    }

    // The server fills in the servlet path: the URI after decoding
    private MockHttpServletRequest request(String method, String uri, String servletPath) {
        MockHttpServletRequest request = new MockHttpServletRequest(method, uri);
        request.setServletPath(servletPath);
        return request;
    }

    private int send(MockHttpServletRequest request) throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, new MockFilterChain());
        return response.getStatus();
    }
}
