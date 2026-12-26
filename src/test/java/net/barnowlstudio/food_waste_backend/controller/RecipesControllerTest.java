package net.barnowlstudio.food_waste_backend.controller;

import jakarta.servlet.http.Cookie;
import net.barnowlstudio.food_waste_backend.AbstractIntegrationTest;
import net.barnowlstudio.food_waste_backend.business.SpoonacularService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RecipesControllerTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SpoonacularService spoonacularService;

    private Cookie registerAndGetCookie(String email) throws Exception {
        return signUp(mockMvc, email).getCookie("access_token");
    }

    @Test
    void getRecipes_ShouldReturn200AndRecipes_WhenAuthenticated() throws Exception {
        Cookie cookie = registerAndGetCookie("test@email.com");
        when(spoonacularService.getRecipes()).thenReturn(List.of());

        mockMvc.perform(get("/api/recipes/load-recipes").cookie(cookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getRecipes_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/recipes/load-recipes"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void searchRecipes_ShouldReturn200AndRecipes_WhenAuthenticated() throws Exception {
        Cookie cookie = registerAndGetCookie("test@email.com");
        when(spoonacularService.getRecipesByName("pasta")).thenReturn(List.of());

        mockMvc.perform(get("/api/recipes/search").param("value", "pasta").cookie(cookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void searchRecipes_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/recipes/search").param("value", "pasta"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getRecipeById_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/recipes/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getRecipesBulk_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/recipes/bulk").param("ids", "1", "2"))
                .andExpect(status().isUnauthorized());
    }
}
