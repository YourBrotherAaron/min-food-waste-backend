package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.barnowlstudio.food_waste_backend.Exceptions.RefreshTokenSupersededException;
import net.barnowlstudio.food_waste_backend.business.RefreshTokenService;
import net.barnowlstudio.food_waste_backend.config.security.JwtProperties;
import net.barnowlstudio.food_waste_backend.config.security.SecureTokenGenerator;
import net.barnowlstudio.food_waste_backend.domain.IssuedRefreshToken;
import net.barnowlstudio.food_waste_backend.domain.RefreshToken;
import net.barnowlstudio.food_waste_backend.domain.RotatedSession;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.persistence.RefreshTokenRepository;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Everything that creates, replaces or revokes a user's tokens locks that user's row first, so those requests take
 * turns. Without it, one token could be exchanged twice, and a session that is refreshing could survive a logout or
 * password change.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final SecureTokenGenerator secureTokenGenerator;
    private final JwtProperties jwtProperties;

    @Override
    @Transactional
    public IssuedRefreshToken createRefreshToken(Long userId) {
        userRepository.findByIdForUpdate(userId);

        Instant sessionExpiresAt = Instant.now().plus(jwtProperties.maxSessionLifetime());
        return issueToken(userId, UUID.randomUUID(), sessionExpiresAt);
    }

    @Override
    @Transactional
    public Optional<RotatedSession> rotateRefreshToken(String rawToken) {
        String tokenHash = secureTokenGenerator.hash(rawToken);

        Optional<User> user = lockOwner(tokenHash);
        Optional<RefreshToken> found = refreshTokenRepository.findByTokenHash(tokenHash);
        if (user.isEmpty() || found.isEmpty()) {
            return Optional.empty();
        }

        RefreshToken token = found.get();
        // Read the clock after getting the lock: waiting for it can take a moment
        Instant now = Instant.now();

        if (token.getRevokedAt() != null) {
            if (now.isBefore(token.getRevokedAt().plus(jwtProperties.rotationGrace()))) {
                throw new RefreshTokenSupersededException();
            }

            // Either this session was ended elsewhere, or someone else has a copy of an old token. The second can't
            // be ruled out, so the whole session ends.
            log.warn("Revoked refresh token used, family={}", token.getFamilyId());
            refreshTokenRepository.revokeFamily(token.getFamilyId(), now);
            return Optional.empty();
        }

        if (!token.getExpiresAt().isAfter(now)) {
            return Optional.empty();
        }

        refreshTokenRepository.save(token.toBuilder().revokedAt(now).build());
        IssuedRefreshToken newToken = issueToken(token.getUserId(), token.getFamilyId(), token.getSessionExpiresAt());
        return Optional.of(new RotatedSession(user.get(), newToken));
    }

    @Override
    @Transactional
    public void revokeRefreshToken(String rawToken) {
        String tokenHash = secureTokenGenerator.hash(rawToken);

        lockOwner(tokenHash);
        refreshTokenRepository.findByTokenHash(tokenHash)
                .ifPresent(token -> refreshTokenRepository.revokeFamily(token.getFamilyId(), Instant.now()));
    }

    @Override
    @Transactional
    public void revokeAllForUser(Long userId) {
        userRepository.findByIdForUpdate(userId);
        refreshTokenRepository.revokeAllByUserId(userId, Instant.now());
    }

    // Revoked tokens stay until they expire as well: they are how reuse is recognised
    @Override
    @Scheduled(cron = "0 0 3 * * *", zone = "UTC")
    @Transactional
    public void deleteOldRefreshTokens() {
        int deleted = refreshTokenRepository.deleteExpiredBefore(
                Instant.now().minus(jwtProperties.refreshTokenRetention()));
        log.info("Deleted {} old refresh tokens", deleted);
    }

    private Optional<User> lockOwner(String tokenHash) {
        return refreshTokenRepository.findUserIdByTokenHash(tokenHash)
                .flatMap(userRepository::findByIdForUpdate);
    }

    private IssuedRefreshToken issueToken(Long userId, UUID familyId, Instant sessionExpiresAt) {
        Instant expiresAt = Instant.now().plus(jwtProperties.refreshTokenLifetime());
        if (expiresAt.isAfter(sessionExpiresAt)) {
            expiresAt = sessionExpiresAt;
        }

        String rawToken = secureTokenGenerator.generate();
        refreshTokenRepository.save(RefreshToken.builder()
                .userId(userId)
                .tokenHash(secureTokenGenerator.hash(rawToken))
                .familyId(familyId)
                .expiresAt(expiresAt)
                .sessionExpiresAt(sessionExpiresAt)
                .build());

        return new IssuedRefreshToken(rawToken, expiresAt);
    }
}
