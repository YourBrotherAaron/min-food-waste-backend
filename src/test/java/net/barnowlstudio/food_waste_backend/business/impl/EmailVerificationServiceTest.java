package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.AbstractIntegrationTest;
import net.barnowlstudio.food_waste_backend.Exceptions.DuplicateEmailException;
import net.barnowlstudio.food_waste_backend.Exceptions.EmailNotVerifiedException;
import net.barnowlstudio.food_waste_backend.Exceptions.InvalidVerificationTokenException;
import net.barnowlstudio.food_waste_backend.business.AuthService;
import net.barnowlstudio.food_waste_backend.business.EmailVerificationService;
import net.barnowlstudio.food_waste_backend.business.UserService;
import net.barnowlstudio.food_waste_backend.config.mail.EmailMessage;
import net.barnowlstudio.food_waste_backend.config.security.SecureTokenGenerator;
import net.barnowlstudio.food_waste_backend.domain.AuthSession;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.MailSendException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Runs without a surrounding test transaction, because emails only go out after a real commit. */
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class EmailVerificationServiceTest extends AbstractIntegrationTest {
    private static final String EMAIL = "jane@verify.test";
    private static final String NEW_EMAIL = "new@verify.test";

    @Autowired private EmailVerificationService emailVerificationService;
    @Autowired private AuthService authService;
    @Autowired private UserService userService;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private SecureTokenGenerator secureTokenGenerator;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private PlatformTransactionManager transactionManager;

    @AfterEach
    void cleanUp() {
        jdbcTemplate.update("DELETE FROM users WHERE email LIKE '%@verify.test'");
    }

    @Test
    void signup_ShouldCreateAnAccountThatCannotLogIn_UntilTheLinkIsOpened() {
        String token = requestSignup(EMAIL);

        assertThrows(BadCredentialsException.class, () -> authService.login(EMAIL, ""));
        assertThrows(BadCredentialsException.class, () -> authService.login(EMAIL, PASSWORD));

        AuthSession session = emailVerificationService.completeSignup(token, " Jane ", PASSWORD);

        assertEquals("Jane", session.user().getName());
        assertTrue(session.user().isEmailVerified());
        assertEquals(EMAIL, authService.login(EMAIL, PASSWORD).user().getEmail());
    }

    @Test
    void signup_ShouldStoreOnlyTheHashOfTheLink() {
        String token = requestSignup(EMAIL);

        assertEquals(1, countTokens(secureTokenGenerator.hash(token)));
        assertEquals(0, countTokens(token));
    }

    @Test
    void signup_ShouldTreatCapitalsAndSpacesAsTheSameAddress() {
        User user = verifiedUser(EMAIL);

        emailVerificationService.requestSignup(" JANE@Verify.Test ");

        assertEquals("You already have an account", lastEmail().subject());
        assertEquals(user.getId(), authService.login(" JANE@Verify.Test ", PASSWORD).user().getId());
    }

    @Test
    void link_ShouldWorkOnlyOnce() {
        String token = requestSignup(EMAIL);
        emailVerificationService.completeSignup(token, "Jane", PASSWORD);

        assertThrows(InvalidVerificationTokenException.class,
                () -> emailVerificationService.completeSignup(token, "Other", "OtherPassword1!"));
        assertDoesNotThrow(() -> authService.login(EMAIL, PASSWORD));
    }

    @Test
    void link_ShouldStopWorking_WhenANewOneIsSent() {
        String oldToken = requestSignup(EMAIL);
        String newToken = requestSignup(EMAIL);

        assertThrows(InvalidVerificationTokenException.class,
                () -> emailVerificationService.completeSignup(oldToken, "Jane", PASSWORD));
        assertDoesNotThrow(() -> emailVerificationService.completeSignup(newToken, "Jane", PASSWORD));
    }

    @Test
    void link_ShouldStopWorking_WhenItIsExpired() {
        String token = requestSignup(EMAIL);
        jdbcTemplate.update("UPDATE email_verification_tokens SET expires_at = now() - interval '1 second'");

        assertThrows(InvalidVerificationTokenException.class,
                () -> emailVerificationService.completeSignup(token, "Jane", PASSWORD));
    }

    @Test
    void link_ShouldLetOnlyOneOfTwoRequestsWin_WhenOpenedAtTheSameTime() throws Exception {
        String token = requestSignup(EMAIL);

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Callable<Boolean> open = () -> {
                try {
                    emailVerificationService.completeSignup(token, "Jane", PASSWORD);
                    return true;
                } catch (InvalidVerificationTokenException e) {
                    return false;
                }
            };
            int winners = 0;
            for (Future<Boolean> result : executor.invokeAll(List.of(open, open))) {
                winners += result.get() ? 1 : 0;
            }
            assertEquals(1, winners);
        }
    }

    @Test
    void link_ShouldOnlyWorkForWhatItWasSentFor() {
        String signupToken = requestSignup(EMAIL);
        assertThrows(InvalidVerificationTokenException.class,
                () -> emailVerificationService.confirmEmailChange(signupToken));

        String changeToken = requestEmailChange(verifiedUser("other@verify.test"), NEW_EMAIL);
        assertThrows(InvalidVerificationTokenException.class,
                () -> emailVerificationService.completeSignup(changeToken, "Jane", PASSWORD));
    }

    @Test
    void link_ShouldNotVerifyAnotherAddressThanItWasSentTo() {
        User existing = existingUser(EMAIL);
        String token = requestEmailChange(existing, NEW_EMAIL);

        assertThrows(InvalidVerificationTokenException.class,
                () -> emailVerificationService.completeSignup(token, "Jane", PASSWORD));
    }

    @Test
    void existingAccount_ShouldConfirmItsAddressOnce_AndKeepItsData() {
        User existing = existingUser(EMAIL);

        assertThrows(BadCredentialsException.class, () -> authService.login(EMAIL, "WrongPassword1!"));
        assertEquals(0, emailCount());
        assertThrows(EmailNotVerifiedException.class, () -> authService.login(EMAIL, PASSWORD));

        AuthSession session = emailVerificationService.completeSignup(tokenIn(lastEmail()), "Jane", "NewPassword1!");

        assertEquals(existing.getId(), session.user().getId());
        assertDoesNotThrow(() -> authService.login(EMAIL, "NewPassword1!"));
        assertThrows(BadCredentialsException.class, () -> authService.login(EMAIL, PASSWORD));
    }

    @Test
    void emailChange_ShouldKeepTheOldAddress_UntilTheNewOneIsConfirmed() {
        User user = verifiedUser(EMAIL);

        User updated = userService.updateUser(user.getId(), NEW_EMAIL, "Jane", PASSWORD);
        assertEquals(EMAIL, updated.getEmail());
        assertDoesNotThrow(() -> authService.login(EMAIL, PASSWORD));
        assertEquals(NEW_EMAIL, lastEmail().to());

        emailVerificationService.confirmEmailChange(tokenIn(lastEmail()));

        assertEquals(user.getId(), authService.login(NEW_EMAIL, PASSWORD).user().getId());
        assertThrows(BadCredentialsException.class, () -> authService.login(EMAIL, PASSWORD));
    }

    @Test
    void emailChange_ShouldTellTheOldAddress_OnceItIsConfirmed() {
        User user = verifiedUser(EMAIL);
        String token = requestEmailChange(user, NEW_EMAIL);
        long emailsBefore = emailCount();

        emailVerificationService.confirmEmailChange(token);

        assertEquals(emailsBefore + 1, emailCount());
        assertEquals(EMAIL, lastEmail().to());
        assertEquals("Your email address was changed", lastEmail().subject());
        assertFalse(lastEmail().body().contains("http"));
        assertFalse(lastEmail().body().contains(NEW_EMAIL));
        verify(emailSender, timeout(5000)).send(lastEmail());
    }

    @Test
    void emailChange_ShouldWork_WhenSomeoneNeverFinishedSigningUpWithThatAddress() {
        User user = verifiedUser(EMAIL);
        requestSignup(NEW_EMAIL);
        String token = requestEmailChange(user, NEW_EMAIL);

        emailVerificationService.confirmEmailChange(token);

        assertEquals(user.getId(), userRepository.findByEmail(NEW_EMAIL).orElseThrow().getId());
    }

    @Test
    void emailChange_ShouldFail_WhenTheAddressWasTakenInTheMeantime() {
        User user = verifiedUser(EMAIL);
        String token = requestEmailChange(user, NEW_EMAIL);
        User other = verifiedUser(NEW_EMAIL);

        assertThrows(DuplicateEmailException.class, () -> emailVerificationService.confirmEmailChange(token));

        assertNotEquals("Your email address was changed", lastEmail().subject());
        assertEquals(other.getId(), userRepository.findByEmail(NEW_EMAIL).orElseThrow().getId());
        assertEquals(EMAIL, userRepository.findById(user.getId()).orElseThrow().getEmail());
    }

    @Test
    void emailChange_ShouldBeCancelled_WhenThePasswordChanges() {
        User user = verifiedUser(EMAIL);
        String token = requestEmailChange(user, NEW_EMAIL);

        userService.changePassword(user.getId(), PASSWORD, "NewPassword1!");

        assertThrows(InvalidVerificationTokenException.class, () -> emailVerificationService.confirmEmailChange(token));
    }

    @Test
    void email_ShouldBeSentInTheBackground_AfterTheCommit() throws Exception {
        CompletableFuture<String> thread = new CompletableFuture<>();
        doAnswer(call -> thread.complete(Thread.currentThread().getName())).when(emailSender).send(any());

        emailVerificationService.requestSignup(EMAIL);

        assertNotEquals(Thread.currentThread().getName(), thread.get(5, TimeUnit.SECONDS));
        verify(emailSender).send(lastEmail());
    }

    @Test
    void email_ShouldNotBeSent_WhenTheChangeIsRolledBack() {
        new TransactionTemplate(transactionManager).executeWithoutResult(transaction -> {
            emailVerificationService.requestSignup(EMAIL);
            transaction.setRollbackOnly();
        });

        verify(emailSender, after(300).never()).send(any());
        assertTrue(userRepository.findByEmail(EMAIL).isEmpty());
    }

    @Test
    void signup_ShouldStillWork_WhenTheMailServerIsDown() {
        doThrow(new MailSendException("down")).when(emailSender).send(any(EmailMessage.class));

        assertDoesNotThrow(() -> emailVerificationService.requestSignup(EMAIL));

        verify(emailSender, timeout(5000)).send(any());
        assertTrue(userRepository.findByEmail(EMAIL).isPresent());
    }

    private String requestSignup(String email) {
        emailVerificationService.requestSignup(email);
        return tokenIn(lastEmail());
    }

    private String requestEmailChange(User user, String newEmail) {
        emailVerificationService.requestEmailChange(user, newEmail);
        return tokenIn(lastEmail());
    }

    private User verifiedUser(String email) {
        return emailVerificationService.completeSignup(requestSignup(email), "Jane", PASSWORD).user();
    }

    /** An account from before email verification. */
    private User existingUser(String email) {
        return userRepository.save(User.builder()
                .email(email).name("Jane").password(passwordEncoder.encode(PASSWORD)).build());
    }

    private int countTokens(String hash) {
        return jdbcTemplate.queryForObject(
                "SELECT count(*) FROM email_verification_tokens WHERE token_hash = ?", Integer.class, hash);
    }
}
