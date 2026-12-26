package net.barnowlstudio.food_waste_backend.config.mail;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Stops someone from flooding one inbox. The rate limits per IP can't: they don't look at the address. */
@Component
public class EmailCooldown {
    private final Map<String, Instant> lastEmails = new ConcurrentHashMap<>();
    private final Duration cooldown;

    public EmailCooldown(EmailProperties emailProperties) {
        this.cooldown = emailProperties.cooldown();
    }

    /** @return false when this address already got an email moments ago */
    public boolean tryStart(String email) {
        Instant now = Instant.now();
        Instant oldest = now.minus(cooldown);

        lastEmails.values().removeIf(sentAt -> !sentAt.isAfter(oldest));
        return lastEmails.putIfAbsent(email, now) == null;
    }
}
