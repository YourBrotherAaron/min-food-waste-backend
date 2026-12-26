package net.barnowlstudio.food_waste_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import net.barnowlstudio.food_waste_backend.AbstractIntegrationTest;
import net.barnowlstudio.food_waste_backend.dto.request.ChangePasswordRequest;
import net.barnowlstudio.food_waste_backend.dto.request.ConfirmEmailChangeRequest;
import net.barnowlstudio.food_waste_backend.dto.request.UpdateUserRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserControllerTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private Cookie registerAndGetCookie(String email) throws Exception {
        return signUp(mockMvc, email).getCookie("access_token");
    }

    @Test
    void getUser_ShouldReturn200AndUserDetails_WhenAuthenticated() throws Exception {
        Cookie cookie = registerAndGetCookie("test@email.com");

        mockMvc.perform(get("/api/users/me").cookie(cookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@email.com"))
                .andExpect(jsonPath("$.name").value("Test User"))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void getUser_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void updateUser_ShouldChangeTheNameNow_AndTheEmailOnlyAfterConfirming() throws Exception {
        Cookie cookie = registerAndGetCookie("test@email.com");

        mockMvc.perform(patch("/api/users/me/update").cookie(cookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UpdateUserRequest("new@email.com", "New Name")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@email.com"))
                .andExpect(jsonPath("$.name").value("New Name"));

        mockMvc.perform(post("/api/auth/confirm-email-change")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ConfirmEmailChangeRequest(tokenIn(lastEmail()))
                        )))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/users/me").cookie(cookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("new@email.com"));
    }

    @Test
    void updateUser_ShouldNotShowThatAnEmailIsTaken() throws Exception {
        registerAndGetCookie("taken@email.com");
        Cookie cookie = registerAndGetCookie("test@email.com");

        mockMvc.perform(patch("/api/users/me/update").cookie(cookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UpdateUserRequest("taken@email.com", "New Name")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@email.com"));

        assertEquals("You already have an account", lastEmail().subject());
    }

    @Test
    void updateUser_ShouldReturn400_WhenEmailFormatIsInvalid() throws Exception {
        Cookie cookie = registerAndGetCookie("test@email.com");

        mockMvc.perform(patch("/api/users/me/update").cookie(cookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UpdateUserRequest("invalidEmail", "New Name")
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad request"));
    }

    @Test
    void updateUser_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(patch("/api/users/me/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UpdateUserRequest("new@email.com", "New Name")
                        )))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void changePassword_ShouldReturn200AndSetNewCookies_WhenCurrentPasswordIsCorrect() throws Exception {
        Cookie cookie = registerAndGetCookie("test@email.com");

        mockMvc.perform(patch("/api/users/me/update-password").cookie(cookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ChangePasswordRequest("Password1!", "NewPassword1!", "NewPassword1!")
                        )))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("access_token"))
                .andExpect(cookie().exists("refresh_token"));
    }

    @Test
    void changePassword_ShouldReturn422_WhenCurrentPasswordIsIncorrect() throws Exception {
        Cookie cookie = registerAndGetCookie("test@email.com");

        mockMvc.perform(patch("/api/users/me/update-password").cookie(cookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ChangePasswordRequest("WrongPassword1!", "NewPassword1!", "NewPassword1!")
                        )))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void changePassword_ShouldReturn400_WhenNewPasswordsDoNotMatch() throws Exception {
        Cookie cookie = registerAndGetCookie("test@email.com");

        mockMvc.perform(patch("/api/users/me/update-password").cookie(cookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ChangePasswordRequest("Password1!", "NewPassword1!", "Different1!")
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad request"));
    }

    @Test
    void changePassword_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(patch("/api/users/me/update-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ChangePasswordRequest("Password1!", "NewPassword1!", "NewPassword1!")
                        )))
                .andExpect(status().isUnauthorized());
    }
}
