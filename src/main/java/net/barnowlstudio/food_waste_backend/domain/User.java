package net.barnowlstudio.food_waste_backend.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Locale;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
@EqualsAndHashCode
public class User {
    private Long id;
    private String email;
    // The name and password are empty until the link in the sign-up email is opened
    private String name;
    private String password;
    private Instant emailVerifiedAt;
    @Builder.Default
    private Units units = Units.METRIC;

    public boolean isEmailVerified() {
        return emailVerifiedAt != null;
    }

    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
