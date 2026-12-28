package net.barnowlstudio.food_waste_backend.persistence;

import net.barnowlstudio.food_waste_backend.domain.EmailVerificationToken;

import java.time.Instant;
import java.util.Optional;

public interface EmailVerificationTokenRepository {
    /** Replaces the link this user already had, if any. */
    void replaceForUser(EmailVerificationToken token);
    Optional<EmailVerificationToken> findByTokenHash(String tokenHash);

    /** @return false when the link was already used, replaced or expired */
    boolean use(String tokenHash, Instant now);
    void deleteByUserId(Long userId);
    int deleteExpiredBefore(Instant cutoff);
}
