package net.barnowlstudio.food_waste_backend.domain;

import java.time.Instant;

/** @param email the address the link was sent to */
public record PasswordResetToken(Long userId, String email, String tokenHash, Instant expiresAt) {}
