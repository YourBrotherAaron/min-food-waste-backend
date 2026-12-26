package net.barnowlstudio.food_waste_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import net.barnowlstudio.food_waste_backend.AbstractIntegrationTest;
import net.barnowlstudio.food_waste_backend.dto.request.AddMealPlanToUserRequest;
import net.barnowlstudio.food_waste_backend.dto.request.CreateUserRequest;
import net.barnowlstudio.food_waste_backend.dto.request.UpdateMealPlanRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MealPlanControllerTest extends AbstractIntegrationTest {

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
    void getUserMealPlans_ShouldReturn200AndEmptyList_WhenUserHasNoMealPlans() throws Exception {
        Cookie cookie = registerAndGetCookie("test@email.com");

        mockMvc.perform(get("/api/meal-plan/me").cookie(cookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getUserMealPlans_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/meal-plan/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getMealPlanById_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/meal-plan/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void addMealPlanToUser_ShouldReturn400_WhenRecipeIdsAreEmpty() throws Exception {
        Cookie cookie = registerAndGetCookie("test@email.com");

        mockMvc.perform(post("/api/meal-plan").cookie(cookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AddMealPlanToUserRequest("My Plan", List.of())
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad request"));
    }

    @Test
    void addMealPlanToUser_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(post("/api/meal-plan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AddMealPlanToUserRequest("My Plan", List.of(1L))
                        )))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void updateUserMealPlan_ShouldReturn400_WhenRequestBodyIsInvalid() throws Exception {
        Cookie cookie = registerAndGetCookie("test@email.com");

        mockMvc.perform(patch("/api/meal-plan/me").cookie(cookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UpdateMealPlanRequest(0L, "x")
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad request"));
    }

    @Test
    void updateUserMealPlan_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(patch("/api/meal-plan/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UpdateMealPlanRequest(1L, "Updated Name")
                        )))
                .andExpect(status().isUnauthorized());
    }
}
