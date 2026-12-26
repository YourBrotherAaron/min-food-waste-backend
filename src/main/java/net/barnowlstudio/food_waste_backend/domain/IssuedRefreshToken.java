package net.barnowlstudio.food_waste_backend.domain;

import java.time.Instant;

/** A refresh token as it goes to the browser; the database only has its hash. */
public record IssuedRefreshToken(String rawToken, Instant expiresAt) {
    @Override
    public String toString() {
        return "IssuedRefreshToken[redacted]";
    }
}
