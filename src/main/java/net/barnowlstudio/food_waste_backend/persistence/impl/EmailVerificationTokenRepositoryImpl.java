package net.barnowlstudio.food_waste_backend.persistence.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.domain.EmailVerificationToken;
import net.barnowlstudio.food_waste_backend.persistence.EmailVerificationTokenRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.EmailVerificationTokenDBRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class EmailVerificationTokenRepositoryImpl implements EmailVerificationTokenRepository {
    private final EmailVerificationTokenDBRepository tokenDBRepository;

    @Override
    public void replaceForUser(EmailVerificationToken token) {
        tokenDBRepository.replaceForUser(token.userId(), token.email(), token.tokenHash(), token.expiresAt());
    }

    @Override
    public Optional<EmailVerificationToken> findByTokenHash(String tokenHash) {
        return tokenDBRepository.findByTokenHash(tokenHash)
                .map(entity -> new EmailVerificationToken(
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
