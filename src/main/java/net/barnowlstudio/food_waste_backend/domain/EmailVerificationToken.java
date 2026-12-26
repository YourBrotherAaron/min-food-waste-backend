package net.barnowlstudio.food_waste_backend.domain;

import java.time.Instant;

/** @param email the address this link proves */
public record EmailVerificationToken(Long userId, String email, String tokenHash, Instant expiresAt) {}
