package net.barnowlstudio.food_waste_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import net.barnowlstudio.food_waste_backend.AbstractIntegrationTest;
import net.barnowlstudio.food_waste_backend.dto.request.ChangePasswordRequest;
import net.barnowlstudio.food_waste_backend.dto.request.ConfirmEmailChangeRequest;
import net.barnowlstudio.food_waste_backend.dto.request.UpdateUserRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
                                new UpdateUserRequest("new@email.com", "New Name", PASSWORD)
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

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "WrongPassword1!"})
    void updateUser_ShouldReturn422AndChangeNothing_WhenTheEmailChangesWithoutTheRightPassword(
            String password) throws Exception {
        Cookie cookie = registerAndGetCookie("test@email.com");
        long emailsBefore = emailCount();

        mockMvc.perform(patch("/api/users/me/update").cookie(cookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UpdateUserRequest("new@email.com", "New Name", password)
                        )))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.title").value("Incorrect password"));

        assertEquals(emailsBefore, emailCount());
        mockMvc.perform(get("/api/users/me").cookie(cookie))
                .andExpect(jsonPath("$.name").value("Test User"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = "test@email.com")
    void updateUser_ShouldChangeOnlyTheName_WithoutAPassword(String email) throws Exception {
        Cookie cookie = registerAndGetCookie("test@email.com");

        mockMvc.perform(patch("/api/users/me/update").cookie(cookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateUserRequest(email, "New Name", null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@email.com"))
                .andExpect(jsonPath("$.name").value("New Name"));
    }

    @Test
    void updateUser_ShouldNotShowThatAnEmailIsTaken() throws Exception {
        registerAndGetCookie("taken@email.com");
        Cookie cookie = registerAndGetCookie("test@email.com");

        mockMvc.perform(patch("/api/users/me/update").cookie(cookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UpdateUserRequest("taken@email.com", "New Name", PASSWORD)
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@email.com"));

        assertEquals("You already have an account", lastEmail().subject());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "invalidEmail"})
    void updateUser_ShouldReturn400_WhenEmailFormatIsInvalid(String invalidEmail) throws Exception {
        Cookie cookie = registerAndGetCookie("test@email.com");

        mockMvc.perform(patch("/api/users/me/update").cookie(cookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UpdateUserRequest(invalidEmail, "New Name", PASSWORD)
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad request"));
    }

    @Test
    void updateUser_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(patch("/api/users/me/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UpdateUserRequest("new@email.com", "New Name", PASSWORD)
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
    void changePassword_ShouldReturn400_WhenTheNewPasswordIsTooLongForBCrypt() throws Exception {
        Cookie cookie = registerAndGetCookie("test@email.com");
        String tooLong = "é".repeat(37); // 74 bytes

        mockMvc.perform(patch("/api/users/me/update-password").cookie(cookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ChangePasswordRequest(PASSWORD, tooLong, tooLong)
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].message").value("New password is too long"));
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

    @Test
    void updateUnits_ShouldBeMetricUntilChanged_AndSurviveOtherChanges() throws Exception {
        Cookie cookie = registerAndGetCookie("test@email.com");
        mockMvc.perform(get("/api/users/me").cookie(cookie)).andExpect(jsonPath("$.units").value("METRIC"));

        mockMvc.perform(put("/api/users/me/units").cookie(cookie)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"units\":\"US\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.units").value("US"))
                .andExpect(jsonPath("$.email").value("test@email.com"));

        mockMvc.perform(patch("/api/users/me/update").cookie(cookie)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"New name\"}"))
                .andExpect(jsonPath("$.units").value("US"));
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"test@email.com\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(jsonPath("$.units").value("US"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"units\":\"STONES\"}", "{}"})
    void updateUnits_ShouldReturn400_WhenInvalid(String json) throws Exception {
        mockMvc.perform(put("/api/users/me/units").cookie(registerAndGetCookie("test@email.com"))
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateUnits_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(put("/api/users/me/units")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"units\":\"US\"}"))
                .andExpect(status().isUnauthorized());
    }
}
