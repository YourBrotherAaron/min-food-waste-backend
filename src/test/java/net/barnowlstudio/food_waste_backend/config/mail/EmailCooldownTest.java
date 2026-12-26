package net.barnowlstudio.food_waste_backend.config.mail;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class EmailCooldownTest {

    @Test
    void tryStart_ShouldRefuseASecondEmailToTheSameAddress_ButNotToAnother() {
        EmailCooldown cooldown = cooldownOf(Duration.ofMinutes(1));

        assertTrue(cooldown.tryStart("jane@email.com"));
        assertFalse(cooldown.tryStart("jane@email.com"));
        assertTrue(cooldown.tryStart("john@email.com"));
    }

    @Test
    void tryStart_ShouldAllowANewEmail_AfterTheCooldown() throws InterruptedException {
        EmailCooldown cooldown = cooldownOf(Duration.ofMillis(20));
        cooldown.tryStart("jane@email.com");

        Thread.sleep(40);

        assertTrue(cooldown.tryStart("jane@email.com"));
    }

    private EmailCooldown cooldownOf(Duration duration) {
        return new EmailCooldown(new EmailProperties("noreply@foodieplanner.test", "http://localhost:3060", duration));
    }
}
