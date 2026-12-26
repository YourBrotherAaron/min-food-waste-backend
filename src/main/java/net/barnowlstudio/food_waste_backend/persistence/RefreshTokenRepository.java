package net.barnowlstudio.food_waste_backend.persistence;

import net.barnowlstudio.food_waste_backend.domain.RefreshToken;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository {
    RefreshToken save(RefreshToken refreshToken);
    Optional<Long> findUserIdByTokenHash(String tokenHash);
    Optional<RefreshToken> findByTokenHash(String tokenHash);
    void revokeFamily(UUID familyId, Instant revokedAt);
    void revokeAllByUserId(Long userId, Instant revokedAt);
    int deleteExpiredBefore(Instant cutoff);
}
