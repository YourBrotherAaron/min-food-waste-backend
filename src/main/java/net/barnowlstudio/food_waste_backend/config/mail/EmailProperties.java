package net.barnowlstudio.food_waste_backend.config.mail;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * @param from        the sender of every email
 * @param frontendUrl where the links in the emails go, without a slash at the end
 * @param cooldown    how long an address has to wait before it gets another email
 */
@ConfigurationProperties(prefix = "app.email")
@Validated
public record EmailProperties(
        @NotBlank @Email
        String from,
        @NotBlank
        String frontendUrl,
        @NotNull
        Duration cooldown
) {}
