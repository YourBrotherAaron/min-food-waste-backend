package net.barnowlstudio.food_waste_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import net.barnowlstudio.food_waste_backend.AbstractIntegrationTest;
import net.barnowlstudio.food_waste_backend.dto.request.CreateUserRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FavoriteRecipeControllerTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private Cookie registerAndGetCookie(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateUserRequest(email, "Test User", "Password1!", "Password1!")
                        )))
                .andExpect(status().isOk())
                .andReturn();

        return result.getResponse().getCookie("access_token");
    }

    @Test
    void getFavorites_ShouldReturn200AndEmptyList_WhenUserHasNoFavorites() throws Exception {
        Cookie cookie = registerAndGetCookie("test@email.com");

        mockMvc.perform(get("/api/favorites/me").cookie(cookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getFavorites_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/favorites/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void addFavorite_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(post("/api/favorites/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void removeFavorite_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(delete("/api/favorites/1"))
                .andExpect(status().isUnauthorized());
    }
}
