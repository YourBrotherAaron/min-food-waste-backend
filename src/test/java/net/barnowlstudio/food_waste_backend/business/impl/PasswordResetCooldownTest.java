package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.config.mail.EmailCooldown;
import net.barnowlstudio.food_waste_backend.config.mail.EmailProperties;
import net.barnowlstudio.food_waste_backend.config.mail.EmailRequested;
import net.barnowlstudio.food_waste_backend.config.security.SecureTokenGenerator;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.persistence.PasswordResetTokenRepository;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** The other tests run without a cooldown, so this one builds the service by hand. */
@ExtendWith(MockitoExtension.class)
class PasswordResetCooldownTest {
    private static final String EMAIL = "jane@email.com";

    @Mock private UserRepository userRepository;
    @Mock private PasswordResetTokenRepository tokenRepository;
    @Mock private ApplicationEventPublisher eventPublisher;

    private EmailCooldown emailCooldown;
    private PasswordResetServiceImpl passwordResetService;

    @BeforeEach
    void setUp() {
        EmailProperties properties =
                new EmailProperties("noreply@foodieplanner.test", "http://localhost:3060", Duration.ofMinutes(1));
        emailCooldown = new EmailCooldown(properties);
        passwordResetService = new PasswordResetServiceImpl(userRepository, tokenRepository, null, null, null,
                new SecureTokenGenerator(), null, new AccountEmails(properties), emailCooldown, eventPublisher);
    }

    @Test
    void request_ShouldSendOneEmail_AndKeepItsLinkWorking_WhenAskedTwiceInAMinute() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(
                User.builder().id(1L).email(EMAIL).emailVerifiedAt(Instant.now()).build()));

        passwordResetService.requestReset(EMAIL);
        passwordResetService.requestReset(EMAIL);

        verify(eventPublisher, times(1)).publishEvent(any(EmailRequested.class));
        verify(tokenRepository, times(1)).replaceForUser(any());
    }

    @Test
    void request_ShouldNotDelayASignup_WhenTheAddressHasNoAccount() {
        passwordResetService.requestReset(EMAIL);

        assertTrue(emailCooldown.tryStart(EMAIL));
    }
}
