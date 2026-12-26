package net.barnowlstudio.food_waste_backend.config.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * @param refreshTokenLifetime  how long a session survives without being used
 * @param maxSessionLifetime    how long a session can last in total, however often it is refreshed
 * @param rotationGrace         how long a replaced refresh token is treated as a late request instead of theft
 * @param refreshTokenRetention how long expired refresh tokens are kept before the daily cleanup deletes them
 */
@ConfigurationProperties(prefix = "jwt")
@Validated
public record JwtProperties(
        @NotBlank @Size(min = 32)
        String secret,
        @NotNull
        Duration accessTokenLifetime,
        @NotNull
        Duration refreshTokenLifetime,
        @NotNull
        Duration maxSessionLifetime,
        @NotNull
        Duration rotationGrace,
        @NotNull
        Duration refreshTokenRetention,
        @NotNull
        Boolean cookieSecure
) {
    @Override
    public String toString() {
        return "JwtProperties[redacted]";
    }
}
