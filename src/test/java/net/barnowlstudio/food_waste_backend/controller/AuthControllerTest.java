package net.barnowlstudio.food_waste_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import net.barnowlstudio.food_waste_backend.AbstractIntegrationTest;
import net.barnowlstudio.food_waste_backend.dto.request.CreateUserRequest;
import net.barnowlstudio.food_waste_backend.dto.request.LoginRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void register_ShouldReturn200AndSetCookies_WhenRequestIsValid() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateUserRequest("test@email.com", "Test User", "Password1!", "Password1!")
                        )))
                .andExpect(status().isOk())
                .andReturn();

        Cookie cookie = result.getResponse().getCookie("access_token");
        assertNotNull(cookie);
        assertTrue(cookie.isHttpOnly());
    }

    @Test
    void register_ShouldReturnBodyWithoutToken_WhenRequestIsValid() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateUserRequest("test@email.com", "Test User", "Password1!", "Password1!")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@email.com"))
                .andExpect(jsonPath("$.name").value("Test User"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.token").doesNotExist());
    }

    @Test
    void register_ShouldReturn409AndNotSetCookie_WhenEmailAlreadyExists() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateUserRequest("test@email.com", "Test User", "Password1!", "Password1!")
                        )))
                .andExpect(status().isOk());

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateUserRequest("test@email.com", "Test User", "Password1!", "Password1!")
                        )))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate email"))
                .andReturn();

        assertNull(result.getResponse().getCookie("access_token"));
    }

    @Test
    void register_ShouldReturn400AndNotSetCookie_WhenEmailFormatIsInvalid() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateUserRequest("invalidEmail", "Test User", "Password1!", "Password1!")
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad request"))
                .andReturn();

        assertNull(result.getResponse().getCookie("access_token"));
    }

    @Test
    void register_ShouldReturn400AndNotSetCookie_WhenPasswordsDoNotMatch() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateUserRequest("test@email.com", "Test User", "Password1!", "Password2!")
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad request"))
                .andReturn();

        assertNull(result.getResponse().getCookie("access_token"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void register_ShouldReturn400AndNotSetCookie_WhenNameIsBlank(String invalidName) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateUserRequest("test@email.com", invalidName, "Password1!", "Password1!")
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad request"))
                .andReturn();

        assertNull(result.getResponse().getCookie("access_token"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void register_ShouldReturn400AndNotSetCookie_WhenEmailIsBlank(String invalidEmail) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateUserRequest(invalidEmail, "testName", "Password1!", "Password1!")
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad request"))
                .andReturn();

        assertNull(result.getResponse().getCookie("access_token"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void register_ShouldReturn400AndNotSetCookie_WhenPasswordsIsBlank(String invalidPassword) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateUserRequest("test@email.com", "testName", invalidPassword, invalidPassword)
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad request"))
                .andReturn();

        assertNull(result.getResponse().getCookie("access_token"));
    }

    @Test
    void login_ShouldReturn200AndSetCookie_WhenCredentialsAreValid() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateUserRequest("test@email.com", "Test User", "Password1!", "Password1!")
                        )))
                .andExpect(status().isOk());

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new LoginRequest("test@email.com", "Password1!")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").doesNotExist())
                .andExpect(jsonPath("$.email").value("test@email.com"))
                .andReturn();

        Cookie cookie = result.getResponse().getCookie("access_token");
        assertNotNull(cookie);
        assertTrue(cookie.isHttpOnly());
    }

    @Test
    void login_ShouldNotSetCookie_WhenPasswordIsIncorrect() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateUserRequest("test@email.com", "Test User", "Password1!", "Password1!")
                        )))
                .andExpect(status().isOk());

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new LoginRequest("test@email.com", "WrongPassword1!")
                        )))
                .andExpect(status().isUnauthorized())
                .andReturn();

        assertNull(result.getResponse().getCookie("access_token"));
    }

    @Test
    void login_ShouldNotSetCookie_WhenUserDoesNotExist() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new LoginRequest("nobody@email.com", "Password1!")
                        )))
                .andExpect(status().isUnauthorized())
                .andReturn();

        assertNull(result.getResponse().getCookie("access_token"));
    }

    @Test
    void login_ShouldReturn400AndNotSetCookie_WhenRequestBodyIsInvalid() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new LoginRequest("invalidEmail", "")
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad request"))
                .andReturn();

        assertNull(result.getResponse().getCookie("access_token"));
    }

    @Test
    void logout_ShouldReturn200AndClearCookies_WhenCalled() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isOk())
                .andReturn();

        Cookie cookie = result.getResponse().getCookie("access_token");
        assertNotNull(cookie);
        assertEquals("", cookie.getValue());
        assertEquals(0, cookie.getMaxAge());
        assertTrue(cookie.isHttpOnly());
    }

    private MockHttpServletResponse register() throws Exception {
        return mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateUserRequest("test@email.com", "Test User", "Password1!", "Password1!")
                        )))
                .andExpect(status().isOk())
                .andReturn().getResponse();
    }

    @Test
    void login_ShouldStillWork_WhenTheBrowserSendsAnInvalidAccessToken() throws Exception {
        register();

        mockMvc.perform(post("/api/auth/login")
                        .cookie(new Cookie("access_token", "expired-or-broken"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("test@email.com", "Password1!"))))
                .andExpect(status().isOk());
    }

    @Test
    void protectedEndpoint_ShouldReturn401_WhenTheAccessTokenIsInvalid() throws Exception {
        mockMvc.perform(get("/api/users/me").cookie(new Cookie("access_token", "expired-or-broken")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refresh_ShouldReturnTheUserAndNewCookies_WithoutAnAccessToken() throws Exception {
        Cookie refreshToken = register().getCookie("refresh_token");

        MockHttpServletResponse response = mockMvc.perform(post("/api/auth/refresh").cookie(refreshToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@email.com"))
                .andReturn().getResponse();

        assertNotEquals(refreshToken.getValue(), response.getCookie("refresh_token").getValue());
        mockMvc.perform(get("/api/users/me").cookie(response.getCookie("access_token")))
                .andExpect(status().isOk());
    }

    @Test
    void refresh_ShouldReturn409AndKeepTheCookies_WhenAnotherTabJustRefreshed() throws Exception {
        Cookie refreshToken = register().getCookie("refresh_token");
        mockMvc.perform(post("/api/auth/refresh").cookie(refreshToken)).andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/refresh").cookie(refreshToken))
                .andExpect(status().isConflict())
                .andExpect(header().doesNotExist("Set-Cookie"));
    }

    @Test
    void refresh_ShouldReturn401AndClearTheCookies_WhenTheTokenIsInvalid() throws Exception {
        mockMvc.perform(post("/api/auth/refresh").cookie(new Cookie("refresh_token", "unknown")))
                .andExpect(status().isUnauthorized())
                .andExpect(cookie().maxAge("access_token", 0))
                .andExpect(cookie().maxAge("refresh_token", 0));
    }

    @Test
    void refresh_ShouldReturn401_WhenThereIsNoToken() throws Exception {
        mockMvc.perform(post("/api/auth/refresh")).andExpect(status().isUnauthorized());
    }

    @Test
    void logout_ShouldEndTheSessionOnTheServer() throws Exception {
        Cookie refreshToken = register().getCookie("refresh_token");

        mockMvc.perform(post("/api/auth/logout").cookie(refreshToken))
                .andExpect(status().isOk())
                .andExpect(cookie().maxAge("refresh_token", 0));

        mockMvc.perform(post("/api/auth/refresh").cookie(refreshToken))
                .andExpect(status().is4xxClientError());
    }
}
