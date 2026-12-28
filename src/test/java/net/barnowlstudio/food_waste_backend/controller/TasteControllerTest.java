package net.barnowlstudio.food_waste_backend.controller;

import jakarta.servlet.http.Cookie;
import net.barnowlstudio.food_waste_backend.AbstractIntegrationTest;
import net.barnowlstudio.food_waste_backend.business.SpoonacularService;
import net.barnowlstudio.food_waste_backend.domain.Cuisine;
import net.barnowlstudio.food_waste_backend.domain.Diet;
import net.barnowlstudio.food_waste_backend.domain.Intolerance;
import net.barnowlstudio.food_waste_backend.domain.Taste;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TasteControllerTest extends AbstractIntegrationTest {
    private static final String TASTE = """
            {"cuisines":["ITALIAN","MIDDLE_EASTERN"],"diet":"VEGETARIAN","intolerances":["TREE_NUT"],"dislikedIngredients":["blue cheese","jalapeño"],"allergyConsent":true}""";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockitoBean
    private SpoonacularService spoonacularService;

    private ResultActions save(Cookie cookie, String json) throws Exception {
        ResultActions result = mockMvc.perform(put("/api/users/me/taste").cookie(cookie)
                .contentType(MediaType.APPLICATION_JSON).content(json));
        // So the next request really reads from the database
        entityManager.flush();
        entityManager.clear();
        return result;
    }

    private Cookie signUpAndGetCookie(String email) throws Exception {
        return signUp(mockMvc, email).getCookie("access_token");
    }

    @Test
    void getTaste_ShouldBeEmpty_WhenNeverFilledIn() throws Exception {
        mockMvc.perform(get("/api/users/me/taste").cookie(signUpAndGetCookie("test@email.com")))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"cuisines":[],"diet":null,"intolerances":[],"dislikedIngredients":[],"allergyConsent":false}""", JsonCompareMode.STRICT));
    }

    @Test
    void saveTaste_ShouldKeepItForThisUserOnly() throws Exception {
        Cookie cookie = signUpAndGetCookie("test@email.com");
        Cookie someoneElse = signUpAndGetCookie("other@email.com");

        save(cookie, TASTE).andExpect(status().isOk()).andExpect(content().json(TASTE));

        mockMvc.perform(get("/api/users/me/taste").cookie(cookie)).andExpect(content().json(TASTE));
        mockMvc.perform(get("/api/users/me/taste").cookie(someoneElse))
                .andExpect(jsonPath("$.cuisines").isEmpty())
                .andExpect(jsonPath("$.intolerances").isEmpty());
    }

    @Test
    void saveTaste_ShouldReplaceTheOldTaste() throws Exception {
        Cookie cookie = signUpAndGetCookie("test@email.com");
        String empty = """
                {"cuisines":[],"diet":null,"intolerances":[],"dislikedIngredients":[]}""";

        save(cookie, TASTE);
        save(cookie, empty);

        mockMvc.perform(get("/api/users/me/taste").cookie(cookie)).andExpect(content().json(empty));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            """
            {"cuisines":["PIZZA"],"intolerances":[],"dislikedIngredients":[]}""",
            """
            {"cuisines":[null],"intolerances":[],"dislikedIngredients":[]}""",
            """
            {"cuisines":[],"dislikedIngredients":[]}""",
            """
            {"cuisines":[],"intolerances":[],"dislikedIngredients":["olives,beef"]}""",
            """
            {"cuisines":[],"intolerances":[],"dislikedIngredients":[" "]}""",
            """
            {"cuisines":[],"intolerances":["PEANUT"],"dislikedIngredients":[]}""",
            """
            {"cuisines":[],"intolerances":["PEANUT"],"dislikedIngredients":[],"allergyConsent":false}"""
    })
    void saveTaste_ShouldReturn400_WhenInvalid(String json) throws Exception {
        save(signUpAndGetCookie("test@email.com"), json).andExpect(status().isBadRequest());
    }

    @Test
    void allergyConsent_ShouldKeepItsMoment_UntilTheAllergiesAreRemoved() throws Exception {
        Cookie cookie = signUpAndGetCookie("test@email.com");
        save(cookie, TASTE);
        jdbcTemplate.update("UPDATE user_tastes SET allergy_consent_at = '2026-01-01T00:00:00Z'");
        entityManager.clear();

        save(cookie, TASTE.replace("VEGETARIAN", "VEGAN")).andExpect(status().isOk());
        assertEquals(1, jdbcTemplate.queryForObject(
                "SELECT count(*) FROM user_tastes WHERE allergy_consent_at = '2026-01-01T00:00:00Z'", Integer.class));

        save(cookie, TASTE.replace("\"TREE_NUT\"", "")).andExpect(jsonPath("$.allergyConsent").value(false));
        assertEquals(1, jdbcTemplate.queryForObject(
                "SELECT count(*) FROM user_tastes WHERE allergy_consent_at IS NULL", Integer.class));
    }

    @Test
    void taste_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/users/me/taste")).andExpect(status().isUnauthorized());
        mockMvc.perform(put("/api/users/me/taste").contentType(MediaType.APPLICATION_JSON).content(TASTE))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void searchAndList_ShouldUseTheSavedTaste() throws Exception {
        Cookie cookie = signUpAndGetCookie("test@email.com");
        save(cookie, TASTE);
        Taste taste = new Taste(List.of(Cuisine.ITALIAN, Cuisine.MIDDLE_EASTERN), Diet.VEGETARIAN,
                List.of(Intolerance.TREE_NUT), List.of("blue cheese", "jalapeño"), true);

        mockMvc.perform(get("/api/recipes/load-recipes").cookie(cookie)).andExpect(status().isOk());
        mockMvc.perform(get("/api/recipes/search").param("value", "soup").cookie(cookie)).andExpect(status().isOk());

        verify(spoonacularService).getRandomRecipes(taste, 40);
        verify(spoonacularService).getRecipesByName("soup", taste.withoutCuisines(), 20);
    }
}
