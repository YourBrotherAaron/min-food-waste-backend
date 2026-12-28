package net.barnowlstudio.food_waste_backend.business.impl;

import jakarta.persistence.EntityManager;
import jakarta.servlet.http.Cookie;
import net.barnowlstudio.food_waste_backend.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DeletingPersonalDataTest extends AbstractIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private EntityManager entityManager;
    @Autowired private PersonalDataCleanup cleanup;

    private ResultActions deleteAccount(Cookie session, String password) throws Exception {
        return mockMvc.perform(post("/api/users/me/delete").cookie(session)
                .contentType(MediaType.APPLICATION_JSON).content("{\"password\":\"" + password + "\"}"));
    }

    private List<String> emails() {
        entityManager.flush();
        return jdbcTemplate.queryForList("SELECT email FROM users ORDER BY email", String.class);
    }

    @Test
    void deleteAccount_ShouldRemoveEverythingOfThisUser_AndNothingOfOthers() throws Exception {
        MockHttpServletResponse session = signUp(mockMvc, "jane@email.com");
        signUp(mockMvc, "other@email.com");
        entityManager.flush();
        jdbcTemplate.update("INSERT INTO detailed_recipe (external_recipe_id, title) VALUES (987654, 'Soup')");
        jdbcTemplate.update("INSERT INTO mealplans (name, user_id, last_opened) SELECT 'Week', id, now() FROM users");
        jdbcTemplate.update("INSERT INTO mealplan_detailed_recipes SELECT m.id, r.id FROM mealplans m, detailed_recipe r");
        jdbcTemplate.update("INSERT INTO user_favorite_recipes (user_id, detailed_recipe_id) SELECT u.id, r.id FROM users u, detailed_recipe r");
        jdbcTemplate.update("INSERT INTO user_tastes (user_id, cuisines, intolerances, disliked_ingredients) SELECT id, '{}', '{PEANUT}', '{}' FROM users");
        jdbcTemplate.update("INSERT INTO password_reset_tokens (user_id, email, token_hash, expires_at) SELECT id, email, email, now() FROM users");
        jdbcTemplate.update("INSERT INTO email_verification_tokens (user_id, email, token_hash, expires_at) SELECT id, email, email, now() FROM users");

        deleteAccount(session.getCookie("access_token"), PASSWORD)
                .andExpect(status().isOk())
                .andExpect(cookie().maxAge("access_token", 0))
                .andExpect(cookie().maxAge("refresh_token", 0));

        assertEquals(List.of("other@email.com"), emails());
        // Every table with a column user_id, so a new table without ON DELETE CASCADE fails here as well
        List<String> tables = jdbcTemplate.queryForList(
                "SELECT table_name FROM information_schema.columns WHERE column_name = 'user_id' AND table_schema = 'public'", String.class);
        assertEquals(6, tables.size(), "Fill the new table above: " + tables);
        for (String table : tables) {
            assertEquals(1, jdbcTemplate.queryForObject("SELECT count(DISTINCT user_id) FROM " + table, Integer.class), table);
        }

        mockMvc.perform(post("/api/auth/refresh").cookie(session.getCookie("refresh_token")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deleteAccount_ShouldKeepTheAccount_WhenThePasswordIsWrongOrMissing() throws Exception {
        Cookie session = signUp(mockMvc, "jane@email.com").getCookie("access_token");

        deleteAccount(session, "WrongPassword1!").andExpect(status().isUnprocessableContent());
        deleteAccount(session, "").andExpect(status().isBadRequest());

        assertEquals(List.of("jane@email.com"), emails());
    }

    @Test
    void deleteAccount_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(post("/api/users/me/delete")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void cleanup_ShouldOnlyDeleteWhatWasNeverConfirmed() throws Exception {
        signUp(mockMvc, "confirmed@email.com");
        entityManager.flush();
        jdbcTemplate.update("INSERT INTO users (email) VALUES ('old@email.com'), ('recent@email.com'), ('no-link@email.com')");
        // Someone from before email verification has a real account, even without a confirmed address
        jdbcTemplate.update("INSERT INTO users (email, name, password) VALUES ('early@email.com', 'Early', 'hash')");
        addLink("email_verification_tokens", "old@email.com", 7);
        addLink("email_verification_tokens", "recent@email.com", 5);
        addLink("email_verification_tokens", "confirmed@email.com", 7);
        addLink("password_reset_tokens", "confirmed@email.com", 7);
        addLink("password_reset_tokens", "early@email.com", 5);

        cleanup.deleteUnconfirmedData();

        assertEquals(List.of("confirmed@email.com", "early@email.com", "recent@email.com"), emails());
        assertEquals(List.of("recent@email.com"), jdbcTemplate.queryForList("SELECT email FROM email_verification_tokens", String.class));
        assertEquals(List.of("early@email.com"), jdbcTemplate.queryForList("SELECT email FROM password_reset_tokens", String.class));
    }

    private void addLink(String table, String email, int daysSinceExpiry) {
        jdbcTemplate.update("INSERT INTO " + table + " (user_id, email, token_hash, expires_at) "
                + "SELECT id, email, email, now() - make_interval(days => ?) FROM users WHERE email = ?", daysSinceExpiry, email);
    }
}
