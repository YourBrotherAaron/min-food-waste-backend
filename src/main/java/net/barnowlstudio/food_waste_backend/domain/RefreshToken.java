package net.barnowlstudio.food_waste_backend.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
@EqualsAndHashCode
public class RefreshToken {
    private Long id;
    private Long userId;
    private String tokenHash;
    // Shared by every token that comes from the same login
    private UUID familyId;
    private Instant expiresAt;
    // Set at login and copied to every token of the family, so refreshing can't extend it
    private Instant sessionExpiresAt;
    private Instant revokedAt;
    private Instant createdAt;
}
