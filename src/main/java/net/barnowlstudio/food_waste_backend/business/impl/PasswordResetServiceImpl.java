package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.Exceptions.InvalidVerificationTokenException;
import net.barnowlstudio.food_waste_backend.business.EmailVerificationService;
import net.barnowlstudio.food_waste_backend.business.PasswordResetService;
import net.barnowlstudio.food_waste_backend.business.RefreshTokenService;
import net.barnowlstudio.food_waste_backend.config.mail.EmailCooldown;
import net.barnowlstudio.food_waste_backend.config.mail.EmailRequested;
import net.barnowlstudio.food_waste_backend.config.security.SecureTokenGenerator;
import net.barnowlstudio.food_waste_backend.domain.AuthSession;
import net.barnowlstudio.food_waste_backend.domain.PasswordResetToken;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.persistence.PasswordResetTokenRepository;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

import static net.barnowlstudio.food_waste_backend.domain.User.normalizeEmail;

@Service
@RequiredArgsConstructor
public class PasswordResetServiceImpl implements PasswordResetService {
    // The email mentions this time as well
    private static final Duration LINK_LIFETIME = Duration.ofHours(1);

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final EmailVerificationService emailVerificationService;
    private final RefreshTokenService refreshTokenService;
    private final AuthSessionFactory authSessionFactory;
    private final SecureTokenGenerator secureTokenGenerator;
    private final PasswordEncoder passwordEncoder;
    private final AccountEmails accountEmails;
    private final EmailCooldown emailCooldown;
    private final ApplicationEventPublisher eventPublisher;

    // An unknown address doesn't start the cooldown: its owner may want to sign up right after this
    @Override
    @Transactional
    public void requestReset(String email) {
        userRepository.findByEmail(normalizeEmail(email)).ifPresent(user -> {
            if (user.isEmailVerified()) {
                sendResetLink(user);
            } else {
                emailVerificationService.sendSignupLink(user);
            }
        });
    }

    @Override
    @Transactional
    public AuthSession resetPassword(String rawToken, String newPassword) {
        PasswordResetToken token = tokenRepository.findByTokenHash(secureTokenGenerator.hash(rawToken))
                .orElseThrow(InvalidVerificationTokenException::new);
        User user = userRepository.findByIdForUpdate(token.userId())
                // Whoever has the old inbox must not get into the account
                .filter(locked -> locked.getEmail().equals(token.email()))
                .orElseThrow(InvalidVerificationTokenException::new);
        if (!tokenRepository.use(token.tokenHash(), Instant.now())) {
            throw new InvalidVerificationTokenException();
        }

        User saved = userRepository.save(user.toBuilder()
                .password(passwordEncoder.encode(newPassword))
                .build());
        // Whoever had a stolen session could also have asked for a different email
        emailVerificationService.cancelEmailChange(saved.getId());
        refreshTokenService.revokeAllForUser(saved.getId());

        return authSessionFactory.openFor(saved);
    }

    @Override
    @Transactional
    public void cancelReset(Long userId) {
        tokenRepository.deleteByUserId(userId);
    }

    private void sendResetLink(User user) {
        if (!emailCooldown.tryStart(user.getEmail())) {
            return;
        }

        String rawToken = secureTokenGenerator.generate();
        tokenRepository.replaceForUser(new PasswordResetToken(
                user.getId(), user.getEmail(), secureTokenGenerator.hash(rawToken), Instant.now().plus(LINK_LIFETIME)));
        eventPublisher.publishEvent(new EmailRequested(accountEmails.resetPassword(user.getEmail(), rawToken)));
    }
}
