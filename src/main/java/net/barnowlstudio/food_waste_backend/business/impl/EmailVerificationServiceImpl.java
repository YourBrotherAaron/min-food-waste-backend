package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.Exceptions.DuplicateEmailException;
import net.barnowlstudio.food_waste_backend.Exceptions.InvalidVerificationTokenException;
import net.barnowlstudio.food_waste_backend.business.EmailVerificationService;
import net.barnowlstudio.food_waste_backend.business.RefreshTokenService;
import net.barnowlstudio.food_waste_backend.config.mail.EmailCooldown;
import net.barnowlstudio.food_waste_backend.config.mail.EmailMessage;
import net.barnowlstudio.food_waste_backend.config.mail.EmailRequested;
import net.barnowlstudio.food_waste_backend.config.security.SecureTokenGenerator;
import net.barnowlstudio.food_waste_backend.domain.AuthSession;
import net.barnowlstudio.food_waste_backend.domain.EmailVerificationToken;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.persistence.EmailVerificationTokenRepository;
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
public class EmailVerificationServiceImpl implements EmailVerificationService {
    // The emails mention this time as well
    private static final Duration LINK_LIFETIME = Duration.ofHours(24);

    private final UserRepository userRepository;
    private final EmailVerificationTokenRepository tokenRepository;
    private final RefreshTokenService refreshTokenService;
    private final AuthSessionFactory authSessionFactory;
    private final SecureTokenGenerator secureTokenGenerator;
    private final PasswordEncoder passwordEncoder;
    private final AccountEmails accountEmails;
    private final EmailCooldown emailCooldown;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public void requestSignup(String email) {
        String address = normalizeEmail(email);
        if (!emailCooldown.tryStart(address)) {
            return;
        }

        userRepository.createIfNew(address);
        User user = userRepository.findByEmail(address).orElseThrow();

        if (user.isEmailVerified()) {
            send(accountEmails.alreadyRegistered(address));
        } else {
            send(accountEmails.confirmSignup(address, issueToken(user.getId(), address)));
        }
    }

    @Override
    @Transactional
    public void sendSignupLink(User user) {
        if (emailCooldown.tryStart(user.getEmail())) {
            send(accountEmails.confirmSignup(user.getEmail(), issueToken(user.getId(), user.getEmail())));
        }
    }

    @Override
    @Transactional
    public AuthSession completeSignup(String rawToken, String name, String password) {
        EmailVerificationToken token = findToken(rawToken);
        User user = lockUser(token);
        // The link only proves the address it was sent to
        if (user.isEmailVerified() || !token.email().equals(user.getEmail())) {
            throw new InvalidVerificationTokenException();
        }
        use(token);

        User verified = userRepository.save(user.toBuilder()
                .name(name.trim())
                .password(passwordEncoder.encode(password))
                .emailVerifiedAt(Instant.now())
                .build());
        refreshTokenService.revokeAllForUser(verified.getId());

        return authSessionFactory.openFor(verified);
    }

    @Override
    @Transactional
    public void requestEmailChange(User user, String newEmail) {
        String address = normalizeEmail(newEmail);
        if (!emailCooldown.tryStart(address)) {
            return;
        }

        boolean taken = userRepository.findByEmail(address).filter(User::isEmailVerified).isPresent();
        if (taken) {
            send(accountEmails.alreadyRegistered(address));
        } else {
            send(accountEmails.confirmEmailChange(address, issueToken(user.getId(), address)));
        }
    }

    @Override
    @Transactional
    public void confirmEmailChange(String rawToken) {
        EmailVerificationToken token = findToken(rawToken);
        User user = lockUser(token);
        if (!user.isEmailVerified()) {
            throw new InvalidVerificationTokenException();
        }
        use(token);

        // Someone typed this address at sign-up but never confirmed it. The owner of the inbox is here now.
        userRepository.deleteUnfinishedByEmail(token.email());
        if (userRepository.findByEmail(token.email()).filter(other -> !other.getId().equals(user.getId())).isPresent()) {
            throw new DuplicateEmailException(token.email());
        }

        userRepository.save(user.toBuilder().email(token.email()).build());
        // Skips the cooldown: otherwise asking for another email just before this would hide the notice
        send(accountEmails.emailChanged(user.getEmail()));
    }

    @Override
    @Transactional
    public void cancelEmailChange(Long userId) {
        tokenRepository.deleteByUserId(userId);
    }

    private String issueToken(Long userId, String email) {
        String rawToken = secureTokenGenerator.generate();
        tokenRepository.replaceForUser(new EmailVerificationToken(
                userId, email, secureTokenGenerator.hash(rawToken), Instant.now().plus(LINK_LIFETIME)));
        return rawToken;
    }

    private EmailVerificationToken findToken(String rawToken) {
        return tokenRepository.findByTokenHash(secureTokenGenerator.hash(rawToken))
                .orElseThrow(InvalidVerificationTokenException::new);
    }

    private User lockUser(EmailVerificationToken token) {
        return userRepository.findByIdForUpdate(token.userId())
                .orElseThrow(InvalidVerificationTokenException::new);
    }

    private void use(EmailVerificationToken token) {
        if (!tokenRepository.use(token.tokenHash(), Instant.now())) {
            throw new InvalidVerificationTokenException();
        }
    }

    private void send(EmailMessage message) {
        eventPublisher.publishEvent(new EmailRequested(message));
    }
}
