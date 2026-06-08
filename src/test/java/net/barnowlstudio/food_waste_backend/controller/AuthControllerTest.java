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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void register_ShouldReturn200AndSetJwtCookie_WhenRequestIsValid() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateUserRequest("test@email.com", "Test User", "Password1!", "Password1!")
                        )))
                .andExpect(status().isOk())
                .andReturn();

        Cookie cookie = result.getResponse().getCookie("jwt");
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

        assertNull(result.getResponse().getCookie("jwt"));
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

        assertNull(result.getResponse().getCookie("jwt"));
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

        assertNull(result.getResponse().getCookie("jwt"));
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

        assertNull(result.getResponse().getCookie("jwt"));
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

        assertNull(result.getResponse().getCookie("jwt"));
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

        assertNull(result.getResponse().getCookie("jwt"));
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

        Cookie jwtCookie = result.getResponse().getCookie("jwt");
        assertNotNull(jwtCookie);
        assertTrue(jwtCookie.isHttpOnly());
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

        assertNull(result.getResponse().getCookie("jwt"));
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

        assertNull(result.getResponse().getCookie("jwt"));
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

        assertNull(result.getResponse().getCookie("jwt"));
    }

    @Test
    void logout_ShouldReturn200AndClearJwtCookie_WhenCalled() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isOk())
                .andReturn();

        Cookie cookie = result.getResponse().getCookie("jwt");
        assertNotNull(cookie);
        assertEquals("", cookie.getValue());
        assertEquals(0, cookie.getMaxAge());
        assertTrue(cookie.isHttpOnly());
    }
}
