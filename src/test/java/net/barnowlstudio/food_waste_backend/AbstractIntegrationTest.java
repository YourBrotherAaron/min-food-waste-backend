package net.barnowlstudio.food_waste_backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.barnowlstudio.food_waste_backend.config.mail.EmailMessage;
import net.barnowlstudio.food_waste_backend.config.mail.EmailRequested;
import net.barnowlstudio.food_waste_backend.config.mail.EmailSender;
import net.barnowlstudio.food_waste_backend.dto.request.SignupRequest;
import net.barnowlstudio.food_waste_backend.dto.request.VerifyEmailRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Transactional
@RecordApplicationEvents
public abstract class AbstractIntegrationTest {

    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    static {
        postgres.start();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
    }

    protected static final String PASSWORD = "Password1!";

    // No test sends real email
    @MockitoBean
    protected EmailSender emailSender;

    @Autowired
    private ApplicationEvents applicationEvents;

    /** Signs up like a real user: ask for the link, then open it. The response has the session cookies. */
    protected MockHttpServletResponse signUp(MockMvc mockMvc, String email) throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SignupRequest(email))))
                .andExpect(status().isAccepted());

        return mockMvc.perform(post("/api/auth/verify-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new VerifyEmailRequest(tokenIn(lastEmail()), "Test User", PASSWORD, PASSWORD))))
                .andExpect(status().isOk())
                .andReturn().getResponse();
    }

    /** The last email the app asked to send. Also works in a test transaction, where nothing is ever committed. */
    protected EmailMessage lastEmail() {
        return applicationEvents.stream(EmailRequested.class)
                .reduce((first, second) -> second)
                .orElseThrow(() -> new AssertionError("No email was requested"))
                .message();
    }

    protected long emailCount() {
        return applicationEvents.stream(EmailRequested.class).count();
    }

    protected static String tokenIn(EmailMessage email) {
        return email.body().split("#token=")[1].split("\\s")[0];
    }
}
