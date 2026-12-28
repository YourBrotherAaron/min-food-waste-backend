package net.barnowlstudio.food_waste_backend.persistence.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.domain.PasswordResetToken;
import net.barnowlstudio.food_waste_backend.persistence.PasswordResetTokenRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.PasswordResetTokenDBRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PasswordResetTokenRepositoryImpl implements PasswordResetTokenRepository {
    private final PasswordResetTokenDBRepository tokenDBRepository;

    @Override
    public void replaceForUser(PasswordResetToken token) {
        tokenDBRepository.replaceForUser(token.userId(), token.email(), token.tokenHash(), token.expiresAt());
    }

    @Override
    public Optional<PasswordResetToken> findByTokenHash(String tokenHash) {
        return tokenDBRepository.findByTokenHash(tokenHash)
                .map(entity -> new PasswordResetToken(
                        entity.getUserId(), entity.getEmail(), entity.getTokenHash(), entity.getExpiresAt()));
    }

    @Override
    public boolean use(String tokenHash, Instant now) {
        return tokenDBRepository.use(tokenHash, now) == 1;
    }

    @Override
    public void deleteByUserId(Long userId) {
        tokenDBRepository.deleteByUserId(userId);
    }

    @Override
    public int deleteExpiredBefore(Instant cutoff) {
        return tokenDBRepository.deleteExpiredBefore(cutoff);
    }
}
