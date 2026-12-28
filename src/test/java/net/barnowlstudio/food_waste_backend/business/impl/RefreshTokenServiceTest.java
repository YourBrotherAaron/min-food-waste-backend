package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.AbstractIntegrationTest;
import net.barnowlstudio.food_waste_backend.Exceptions.RefreshTokenSupersededException;
import net.barnowlstudio.food_waste_backend.business.AuthService;
import net.barnowlstudio.food_waste_backend.business.RefreshTokenService;
import net.barnowlstudio.food_waste_backend.business.UserService;
import net.barnowlstudio.food_waste_backend.config.security.SecureTokenGenerator;
import net.barnowlstudio.food_waste_backend.domain.AuthSession;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Runs without a surrounding test transaction: every call commits by itself, like real requests do. That is the only
 * way to see that a revocation is really stored, and to let two requests overlap.
 */
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class RefreshTokenServiceTest extends AbstractIntegrationTest {
    @Autowired private RefreshTokenService refreshTokenService;
    @Autowired private AuthService authService;
    @Autowired private UserService userService;
    @Autowired private AuthSessionFactory authSessionFactory;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private SecureTokenGenerator secureTokenGenerator;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private PlatformTransactionManager transactionManager;

    private User user;

    @BeforeEach
    void setUp() {
        user = userRepository.save(User.builder()
                .email(UUID.randomUUID() + "@email.com")
                .name("Test User")
                .password(passwordEncoder.encode(PASSWORD))
                .emailVerifiedAt(Instant.now())
                .build());
    }

    @AfterEach
    void cleanUp() {
        jdbcTemplate.update("DELETE FROM users WHERE id = ?", user.getId());
    }

    @Test
    void create_ShouldStoreOnlyTheHash() {
        String token = newSession();

        assertEquals(1, count("token_hash = ?", secureTokenGenerator.hash(token)));
        assertEquals(0, count("token_hash = ?", token));
    }

    @Test
    void rotate_ShouldReplaceTheToken() {
        String first = newSession();

        String second = rotate(first);

        assertNotEquals(first, second);
        assertTrue(isRevoked(first));
        assertFalse(isRevoked(second));
        assertDoesNotThrow(() -> rotate(second));
    }

    @Test
    void rotate_ShouldReturnEmpty_ForAnUnknownToken() {
        assertTrue(refreshTokenService.rotateRefreshToken("unknown").isEmpty());
    }

    @Test
    void rotate_ShouldReturnEmpty_ForAnExpiredToken() {
        String token = newSession();
        update(token, "expires_at", Instant.now().minusSeconds(1));

        assertTrue(refreshTokenService.rotateRefreshToken(token).isEmpty());
    }

    @Test
    void rotate_ShouldKeepTheSession_WhenATokenWasReplacedMomentsAgo() {
        String first = newSession();
        String second = rotate(first);

        assertThrows(RefreshTokenSupersededException.class, () -> refreshTokenService.rotateRefreshToken(first));

        assertFalse(isRevoked(second));
    }

    @Test
    void rotate_ShouldEndTheSession_WhenAnOldTokenIsReused() {
        String first = newSession();
        String second = rotate(first);
        String otherDevice = newSession();
        update(first, "revoked_at", Instant.now().minusSeconds(11));

        assertTrue(refreshTokenService.rotateRefreshToken(first).isEmpty());

        assertTrue(isRevoked(second));
        assertFalse(isRevoked(otherDevice));
    }

    @Test
    void rotate_ShouldNeverExtendTheSessionPastItsMaximum() {
        String first = newSession();
        Instant sessionEnd = Instant.now().plus(Duration.ofDays(2));
        update(first, "session_expires_at", sessionEnd);

        var rotated = refreshTokenService.rotateRefreshToken(first).orElseThrow().refreshToken();

        assertEquals(sessionEnd.toEpochMilli(), rotated.expiresAt().toEpochMilli(), 1);
        String third = rotate(rotated.rawToken());
        assertEquals(1, count("token_hash = ? AND expires_at = session_expires_at", secureTokenGenerator.hash(third)));
    }

    @Test
    void create_ShouldLast14DaysUnused_And90DaysInTotal() {
        String hash = secureTokenGenerator.hash(newSession());

        // In hours: the database counts days in local time, which is an hour off when the clocks change in between
        assertEquals(1, count("token_hash = ? AND expires_at BETWEEN now() + interval '336 hours' - interval '1 minute' "
                + "AND now() + interval '336 hours' + interval '1 minute'", hash));
        assertEquals(1, count("token_hash = ? AND session_expires_at BETWEEN now() + interval '2160 hours' - interval '1 minute' "
                + "AND now() + interval '2160 hours' + interval '1 minute'", hash));
    }

    @Test
    void logout_ShouldEndOnlyThisSession() {
        String token = newSession();
        String otherDevice = newSession();

        authService.logout(token);

        assertTrue(isRevoked(token));
        assertFalse(isRevoked(otherDevice));
    }

    @Test
    void changePassword_ShouldEndEveryOtherSession_AndKeepThisDeviceLoggedIn() {
        String phone = newSession();
        String laptop = newSession();

        AuthSession session = userService.changePassword(user.getId(), PASSWORD, "NewPassword1!");

        assertTrue(isRevoked(phone));
        assertTrue(isRevoked(laptop));
        assertDoesNotThrow(() -> rotate(session.refreshToken().rawToken()));
    }

    @Test
    void deleteOldRefreshTokens_ShouldKeepTokensUntil14DaysAfterTheyExpire() {
        String old = newSession();
        String recent = newSession();
        String active = newSession();
        update(old, "expires_at", Instant.now().minus(Duration.ofDays(15)));
        update(recent, "expires_at", Instant.now().minus(Duration.ofDays(13)));

        refreshTokenService.deleteOldRefreshTokens();

        assertEquals(0, count("token_hash = ?", secureTokenGenerator.hash(old)));
        assertEquals(1, count("token_hash = ?", secureTokenGenerator.hash(recent)));
        assertEquals(1, count("token_hash = ?", secureTokenGenerator.hash(active)));
    }

    @Test
    void overlap_ShouldLetOnlyOneOfTwoRotationsWin() {
        String token = newSession();

        ExecutionException e = assertThrows(ExecutionException.class,
                () -> overlap(() -> rotate(token), () -> rotate(token)));

        assertInstanceOf(RefreshTokenSupersededException.class, e.getCause());
        assertEquals(1, activeTokens());
    }

    @Test
    void overlap_ShouldEndASessionThatIsRefreshing_WhenThePasswordChanges() throws Exception {
        String token = newSession();

        overlap(() -> rotate(token), () -> userService.changePassword(user.getId(), PASSWORD, "NewPassword1!"));

        // Only the session of the device that changed the password
        assertEquals(1, activeTokens());
    }

    @Test
    void overlap_ShouldEndASessionThatIsRefreshing_WhenLoggingOut() throws Exception {
        String token = newSession();

        overlap(() -> rotate(token), () -> {
            authService.logout(token);
            return null;
        });

        assertEquals(0, activeTokens());
    }

    @Test
    void overlap_ShouldRejectALogin_WhenThePasswordChangesAfterItWasChecked() {
        ExecutionException e = assertThrows(ExecutionException.class, () -> overlap(
                () -> userService.changePassword(user.getId(), PASSWORD, "NewPassword1!"),
                () -> authSessionFactory.openFor(user)));

        assertInstanceOf(BadCredentialsException.class, e.getCause());
        assertEquals(1, activeTokens());
    }

    /** Starts the second action while the first one is done but not committed yet. */
    private void overlap(Supplier<?> first, Supplier<?> second) throws Exception {
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            Future<?> result = new TransactionTemplate(transactionManager).execute(status -> {
                first.get();
                Future<?> started = executor.submit(second::get);
                waitUntilBlocked(started);
                return started;
            });
            result.get(10, TimeUnit.SECONDS);
        }
    }

    // PostgreSQL reports the second request as waiting for a lock. Finishing without waiting would be the bug.
    private void waitUntilBlocked(Future<?> request) {
        long deadline = System.nanoTime() + Duration.ofSeconds(10).toNanos();
        while (System.nanoTime() < deadline && !request.isDone()) {
            Integer waiting = jdbcTemplate.queryForObject(
                    "SELECT count(*) FROM pg_locks WHERE NOT granted", Integer.class);
            if (waiting != null && waiting > 0) {
                return;
            }
            Thread.onSpinWait();
        }
        fail("The second request did not wait for the first one");
    }

    private String newSession() {
        return refreshTokenService.createRefreshToken(user.getId()).rawToken();
    }

    private String rotate(String token) {
        return refreshTokenService.rotateRefreshToken(token).orElseThrow().refreshToken().rawToken();
    }

    private boolean isRevoked(String token) {
        return count("token_hash = ? AND revoked_at IS NOT NULL", secureTokenGenerator.hash(token)) == 1;
    }

    private int activeTokens() {
        return count("user_id = ? AND revoked_at IS NULL", user.getId());
    }

    private int count(String where, Object value) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM refresh_tokens WHERE " + where, Integer.class, value);
        return count == null ? 0 : count;
    }

    private void update(String token, String column, Instant value) {
        jdbcTemplate.update("UPDATE refresh_tokens SET " + column + " = ? WHERE token_hash = ?",
                java.sql.Timestamp.from(value), secureTokenGenerator.hash(token));
    }
}
