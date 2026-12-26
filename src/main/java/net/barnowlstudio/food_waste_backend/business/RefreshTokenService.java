package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.domain.IssuedRefreshToken;
import net.barnowlstudio.food_waste_backend.domain.RotatedSession;

import java.util.Optional;

public interface RefreshTokenService {
    /** Starts a new session (token family). */
    IssuedRefreshToken createRefreshToken(Long userId);

    /**
     * Replaces a refresh token by a new one. Empty when the token can't be used. It doesn't throw in that case,
     * because an exception would roll back the revocation of a stolen family.
     */
    Optional<RotatedSession> rotateRefreshToken(String rawToken);

    /** Ends the session this token belongs to. */
    void revokeRefreshToken(String rawToken);

    void revokeAllForUser(Long userId);

    void deleteOldRefreshTokens();
}
