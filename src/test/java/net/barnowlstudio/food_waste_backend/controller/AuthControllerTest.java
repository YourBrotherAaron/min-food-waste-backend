package net.barnowlstudio.food_waste_backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import net.barnowlstudio.food_waste_backend.AbstractIntegrationTest;
import net.barnowlstudio.food_waste_backend.dto.request.ConfirmEmailChangeRequest;
import net.barnowlstudio.food_waste_backend.dto.request.ForgotPasswordRequest;
import net.barnowlstudio.food_waste_backend.dto.request.LoginRequest;
import net.barnowlstudio.food_waste_backend.dto.request.ResetPasswordRequest;
import net.barnowlstudio.food_waste_backend.dto.request.SignupRequest;
import net.barnowlstudio.food_waste_backend.dto.request.VerifyEmailRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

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
    void register_ShouldReturn202WithoutASession_AndSendALink() throws Exception {
        MockHttpServletResponse response = register("test@email.com");

        assertEquals("", response.getContentAsString());
        assertNull(response.getHeader("Set-Cookie"));
        assertEquals("test@email.com", lastEmail().to());
        assertTrue(lastEmail().body().contains("http://localhost:3060/verify-email#token="));
    }

    @Test
    void register_ShouldAnswerTheSame_WhenEmailAlreadyHasAnAccount() throws Exception {
        signUp(mockMvc, "test@email.com");

        MockHttpServletResponse response = register("test@email.com");

        assertEquals("", response.getContentAsString());
        assertNull(response.getHeader("Set-Cookie"));
        assertEquals("You already have an account", lastEmail().subject());
        assertFalse(lastEmail().body().contains("token"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "invalidEmail"})
    void register_ShouldReturn400_WhenEmailIsInvalid(String invalidEmail) throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SignupRequest(invalidEmail))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad request"));

        assertEquals(0, emailCount());
    }

    @Test
    void verifyEmail_ShouldSignIn_AndReturnTheUserWithoutToken() throws Exception {
        MockHttpServletResponse response = signUp(mockMvc, "test@email.com");

        assertTrue(response.getCookie("access_token").isHttpOnly());
        assertTrue(response.getCookie("refresh_token").isHttpOnly());
        JsonNode body = objectMapper.readTree(response.getContentAsString());
        assertEquals("test@email.com", body.get("email").asText());
        assertEquals("Test User", body.get("name").asText());
        assertTrue(body.has("id"));
        assertFalse(body.has("token"));
    }

    @Test
    void verifyEmail_ShouldReturn400AndNotSetCookies_WhenTheLinkIsUnknown() throws Exception {
        mockMvc.perform(verifyEmail("unknown", "Test User", PASSWORD, PASSWORD))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid verification token"))
                .andExpect(header().doesNotExist("Set-Cookie"));
    }

    @ParameterizedTest
    @CsvSource({
            "'', Password1!, Password1!",
            "' ', Password1!, Password1!",
            "Test User, '', ''",
            "Test User, short, short",
            "Test User, Password1!, Password2!"
    })
    void verifyEmail_ShouldReturn400AndKeepTheLinkWorking_WhenTheFormIsInvalid(
            String name, String password, String confirmPassword) throws Exception {
        register("test@email.com");
        String token = tokenIn(lastEmail());

        mockMvc.perform(verifyEmail(token, name, password, confirmPassword))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad request"));

        mockMvc.perform(verifyEmail(token, "Test User", PASSWORD, PASSWORD)).andExpect(status().isOk());
    }

    @Test
    void verifyEmail_ShouldReturn400_OnlyWhenThePasswordIsTooLongForBCrypt() throws Exception {
        register("test@email.com");
        String token = tokenIn(lastEmail());
        String longest = "é".repeat(36); // 72 bytes
        String tooLong = longest + "a";

        mockMvc.perform(verifyEmail(token, "Test User", tooLong, tooLong))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].message").value("Password is too long"));

        mockMvc.perform(verifyEmail(token, "Test User", longest, longest)).andExpect(status().isOk());
    }

    @Test
    void confirmEmailChange_ShouldReturn400_WhenTheLinkIsUnknown() throws Exception {
        mockMvc.perform(post("/api/auth/confirm-email-change")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ConfirmEmailChangeRequest("unknown"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid verification token"));
    }

    @Test
    void forgotPassword_ShouldAnswerTheSame_WhetherOrNotTheAddressHasAnAccount() throws Exception {
        signUp(mockMvc, "test@email.com");
        long emailsBefore = emailCount();

        MockHttpServletResponse known = forgotPassword("test@email.com");
        assertEquals(emailsBefore + 1, emailCount());
        assertTrue(lastEmail().body().contains("http://localhost:3060/reset-password#token="));

        MockHttpServletResponse unknown = forgotPassword("nobody@email.com");
        assertEquals(emailsBefore + 1, emailCount());

        assertEquals("", known.getContentAsString());
        assertEquals(known.getContentAsString(), unknown.getContentAsString());
        assertEquals(known.getHeaderNames(), unknown.getHeaderNames());
        assertNull(known.getHeader("Set-Cookie"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "invalidEmail"})
    void forgotPassword_ShouldReturn400_WhenEmailIsInvalid(String invalidEmail) throws Exception {
        mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ForgotPasswordRequest(invalidEmail))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad request"));
    }

    @Test
    void resetPassword_ShouldSignIn() throws Exception {
        signUp(mockMvc, "test@email.com");
        forgotPassword("test@email.com");

        MockHttpServletResponse response = mockMvc.perform(
                        resetPassword(tokenIn(lastEmail()), "NewPassword1!", "NewPassword1!"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@email.com"))
                .andExpect(jsonPath("$.token").doesNotExist())
                .andReturn().getResponse();

        assertTrue(response.getCookie("refresh_token").isHttpOnly());
        mockMvc.perform(get("/api/users/me").cookie(response.getCookie("access_token")))
                .andExpect(status().isOk());
    }

    @Test
    void resetPassword_ShouldReturn400AndNotSetCookies_WhenTheLinkIsUnknown() throws Exception {
        mockMvc.perform(resetPassword("unknown", PASSWORD, PASSWORD))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid verification token"))
                .andExpect(header().doesNotExist("Set-Cookie"));
    }

    @ParameterizedTest
    @CsvSource({
            "'', ''",
            "short, short",
            "Password1!, Password2!"
    })
    void resetPassword_ShouldReturn400AndKeepTheLinkWorking_WhenTheFormIsInvalid(
            String password, String confirmPassword) throws Exception {
        signUp(mockMvc, "test@email.com");
        forgotPassword("test@email.com");
        String token = tokenIn(lastEmail());

        mockMvc.perform(resetPassword(token, password, confirmPassword))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad request"));

        mockMvc.perform(resetPassword(token, "NewPassword1!", "NewPassword1!")).andExpect(status().isOk());
    }

    @Test
    void resetPassword_ShouldReturn400_OnlyWhenThePasswordIsTooLongForBCrypt() throws Exception {
        signUp(mockMvc, "test@email.com");
        forgotPassword("test@email.com");
        String token = tokenIn(lastEmail());
        String longest = "é".repeat(36); // 72 bytes
        String tooLong = longest + "a";

        mockMvc.perform(resetPassword(token, tooLong, tooLong))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].message").value("Password is too long"));

        mockMvc.perform(resetPassword(token, longest, longest)).andExpect(status().isOk());
    }

    @Test
    void login_ShouldReturn200AndSetCookie_WhenCredentialsAreValid() throws Exception {
        signUp(mockMvc, "test@email.com");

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
        signUp(mockMvc, "test@email.com");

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

    private MockHttpServletResponse register(String email) throws Exception {
        return mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SignupRequest(email))))
                .andExpect(status().isAccepted())
                .andReturn().getResponse();
    }

    private MockHttpServletResponse forgotPassword(String email) throws Exception {
        return mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ForgotPasswordRequest(email))))
                .andExpect(status().isAccepted())
                .andReturn().getResponse();
    }

    private MockHttpServletRequestBuilder resetPassword(
            String token, String password, String confirmPassword) throws Exception {
        return post("/api/auth/reset-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        new ResetPasswordRequest(token, password, confirmPassword)));
    }

    private MockHttpServletRequestBuilder verifyEmail(
            String token, String name, String password, String confirmPassword) throws Exception {
        return post("/api/auth/verify-email")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        new VerifyEmailRequest(token, name, password, confirmPassword)));
    }

    @Test
    void login_ShouldStillWork_WhenTheBrowserSendsAnInvalidAccessToken() throws Exception {
        signUp(mockMvc, "test@email.com");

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
        Cookie refreshToken = signUp(mockMvc, "test@email.com").getCookie("refresh_token");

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
        Cookie refreshToken = signUp(mockMvc, "test@email.com").getCookie("refresh_token");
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
        Cookie refreshToken = signUp(mockMvc, "test@email.com").getCookie("refresh_token");

        mockMvc.perform(post("/api/auth/logout").cookie(refreshToken))
                .andExpect(status().isOk())
                .andExpect(cookie().maxAge("refresh_token", 0));

        mockMvc.perform(post("/api/auth/refresh").cookie(refreshToken))
                .andExpect(status().is4xxClientError());
    }
}
