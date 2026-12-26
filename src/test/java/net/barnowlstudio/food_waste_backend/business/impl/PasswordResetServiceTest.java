package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.AbstractIntegrationTest;
import net.barnowlstudio.food_waste_backend.Exceptions.InvalidVerificationTokenException;
import net.barnowlstudio.food_waste_backend.business.AuthService;
import net.barnowlstudio.food_waste_backend.business.EmailVerificationService;
import net.barnowlstudio.food_waste_backend.business.PasswordResetService;
import net.barnowlstudio.food_waste_backend.business.UserService;
import net.barnowlstudio.food_waste_backend.config.security.SecureTokenGenerator;
import net.barnowlstudio.food_waste_backend.domain.AuthSession;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

/** Runs without a surrounding test transaction, so requests at the same moment really wait for each other. */
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class PasswordResetServiceTest extends AbstractIntegrationTest {
    private static final String EMAIL = "jane@reset.test";
    private static final String NEW_EMAIL = "new@reset.test";
    private static final String NEW_PASSWORD = "NewPassword1!";

    @Autowired private PasswordResetService passwordResetService;
    @Autowired private EmailVerificationService emailVerificationService;
    @Autowired private AuthService authService;
    @Autowired private UserService userService;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private SecureTokenGenerator secureTokenGenerator;
    @Autowired private JdbcTemplate jdbcTemplate;

    @AfterEach
    void cleanUp() {
        jdbcTemplate.update("DELETE FROM users WHERE email LIKE '%@reset.test'");
    }

    @Test
    void reset_ShouldReplaceThePassword_AndLogIn() {
        User user = verifiedUser(EMAIL);
        String token = requestReset(" JANE@Reset.Test ");

        AuthSession session = passwordResetService.resetPassword(token, NEW_PASSWORD);

        assertEquals(user.getId(), session.user().getId());
        assertEquals(user.getName(), session.user().getName());
        assertTrue(authService.refresh(session.refreshToken().rawToken()).isPresent());
        assertDoesNotThrow(() -> authService.login(EMAIL, NEW_PASSWORD));
        assertThrows(BadCredentialsException.class, () -> authService.login(EMAIL, PASSWORD));
    }

    @Test
    void request_ShouldNotChangeAnythingYet() {
        verifiedUser(EMAIL);
        String session = authService.login(EMAIL, PASSWORD).refreshToken().rawToken();

        requestReset(EMAIL);

        assertTrue(authService.refresh(session).isPresent());
        assertDoesNotThrow(() -> authService.login(EMAIL, PASSWORD));
    }

    @Test
    void request_ShouldSendNothing_WhenTheAddressHasNoAccount() {
        passwordResetService.requestReset(EMAIL);

        assertEquals(0, emailCount());
        assertTrue(userRepository.findByEmail(EMAIL).isEmpty());
    }

    @Test
    void request_ShouldSendTheSignupLink_WhenSignupWasNeverFinished() {
        emailVerificationService.requestSignup(EMAIL);

        passwordResetService.requestReset(EMAIL);

        assertEquals("Confirm your email address", lastEmail().subject());
        assertTokenIsNoResetLink(tokenIn(lastEmail()));
        assertDoesNotThrow(() -> emailVerificationService.completeSignup(tokenIn(lastEmail()), "Jane", PASSWORD));
    }

    @Test
    void request_ShouldSendTheSignupLink_ToAnAccountFromBeforeEmailVerification() {
        User existing = userRepository.save(User.builder()
                .email(EMAIL).name("Jane").password(passwordEncoder.encode(PASSWORD)).build());

        passwordResetService.requestReset(EMAIL);
        AuthSession session = emailVerificationService.completeSignup(tokenIn(lastEmail()), "Jane", NEW_PASSWORD);

        assertEquals(existing.getId(), session.user().getId());
        assertDoesNotThrow(() -> authService.login(EMAIL, NEW_PASSWORD));
    }

    @Test
    void link_ShouldBeStoredAsAHash_AndExpireAfterAnHour() {
        verifiedUser(EMAIL);
        String token = requestReset(EMAIL);

        Instant expiresAt = jdbcTemplate.queryForObject(
                "SELECT expires_at FROM password_reset_tokens WHERE token_hash = ?",
                (row, number) -> row.getTimestamp(1).toInstant(), secureTokenGenerator.hash(token));

        Duration lifetime = Duration.between(Instant.now(), expiresAt);
        assertTrue(lifetime.compareTo(Duration.ofHours(1)) <= 0);
        assertTrue(lifetime.compareTo(Duration.ofMinutes(59)) > 0);
    }

    @Test
    void link_ShouldStopWorking_WhenItIsExpired() {
        verifiedUser(EMAIL);
        String token = requestReset(EMAIL);
        jdbcTemplate.update("UPDATE password_reset_tokens SET expires_at = now() - interval '1 second'");

        assertTokenIsNoResetLink(token);
        assertDoesNotThrow(() -> authService.login(EMAIL, PASSWORD));
    }

    @Test
    void link_ShouldWorkOnlyOnce() {
        verifiedUser(EMAIL);
        String token = requestReset(EMAIL);
        passwordResetService.resetPassword(token, NEW_PASSWORD);

        assertTokenIsNoResetLink(token);
        assertDoesNotThrow(() -> authService.login(EMAIL, NEW_PASSWORD));
    }

    @Test
    void link_ShouldStopWorking_WhenANewOneIsSent() {
        verifiedUser(EMAIL);
        String oldToken = requestReset(EMAIL);
        String newToken = requestReset(EMAIL);

        assertTokenIsNoResetLink(oldToken);
        assertDoesNotThrow(() -> passwordResetService.resetPassword(newToken, NEW_PASSWORD));
    }

    @Test
    void link_ShouldStopWorking_WhenTheUserChangesThePasswordInTheMeantime() {
        User user = verifiedUser(EMAIL);
        String token = requestReset(EMAIL);

        userService.changePassword(user.getId(), PASSWORD, NEW_PASSWORD);

        assertTokenIsNoResetLink(token);
    }

    @Test
    void link_ShouldStopWorking_WhenTheAccountMovedToAnotherAddress() {
        User user = verifiedUser(EMAIL);
        String resetToken = requestReset(EMAIL);
        emailVerificationService.requestEmailChange(user, NEW_EMAIL);
        emailVerificationService.confirmEmailChange(tokenIn(lastEmail()));

        assertTokenIsNoResetLink(resetToken);
        assertDoesNotThrow(() -> authService.login(NEW_EMAIL, PASSWORD));
    }

    @Test
    void link_ShouldOnlyWorkForAPasswordReset() {
        verifiedUser(EMAIL);
        String token = requestReset(EMAIL);

        assertThrows(InvalidVerificationTokenException.class,
                () -> emailVerificationService.completeSignup(token, "Jane", NEW_PASSWORD));
        assertThrows(InvalidVerificationTokenException.class,
                () -> emailVerificationService.confirmEmailChange(token));
    }

    @Test
    void link_ShouldLetOnlyOneOfTwoRequestsWin_WhenOpenedAtTheSameTime() throws Exception {
        verifiedUser(EMAIL);
        String token = requestReset(EMAIL);

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            List<Future<Optional<String>>> results = executor.invokeAll(List.of(
                    resetTo(token, "FirstPassword1!"), resetTo(token, "SecondPassword1!")));

            List<String> winners = List.of(results.get(0).get(), results.get(1).get()).stream()
                    .flatMap(Optional::stream).toList();
            assertEquals(1, winners.size());
            assertDoesNotThrow(() -> authService.login(EMAIL, winners.getFirst()));
        }
    }

    @Test
    void reset_ShouldEndAllOtherSessions() {
        verifiedUser(EMAIL);
        String laptop = authService.login(EMAIL, PASSWORD).refreshToken().rawToken();
        String phone = authService.login(EMAIL, PASSWORD).refreshToken().rawToken();

        passwordResetService.resetPassword(requestReset(EMAIL), NEW_PASSWORD);

        // Skip the moment in which a replaced token still gets a "try again" answer
        jdbcTemplate.update("UPDATE refresh_tokens SET revoked_at = revoked_at - interval '1 minute'");
        assertTrue(authService.refresh(laptop).isEmpty());
        assertTrue(authService.refresh(phone).isEmpty());
    }

    @Test
    void reset_ShouldCancelAPendingEmailChange() {
        User user = verifiedUser(EMAIL);
        emailVerificationService.requestEmailChange(user, NEW_EMAIL);
        String changeToken = tokenIn(lastEmail());

        passwordResetService.resetPassword(requestReset(EMAIL), NEW_PASSWORD);

        assertThrows(InvalidVerificationTokenException.class,
                () -> emailVerificationService.confirmEmailChange(changeToken));
    }

    private Callable<Optional<String>> resetTo(String token, String password) {
        return () -> {
            try {
                passwordResetService.resetPassword(token, password);
                return Optional.of(password);
            } catch (InvalidVerificationTokenException e) {
                return Optional.empty();
            }
        };
    }

    private void assertTokenIsNoResetLink(String token) {
        assertThrows(InvalidVerificationTokenException.class,
                () -> passwordResetService.resetPassword(token, "OtherPassword1!"));
    }

    private String requestReset(String email) {
        passwordResetService.requestReset(email);
        assertEquals("Choose a new password", lastEmail().subject());
        return tokenIn(lastEmail());
    }

    private User verifiedUser(String email) {
        emailVerificationService.requestSignup(email);
        return emailVerificationService.completeSignup(tokenIn(lastEmail()), "Jane", PASSWORD).user();
    }
}
