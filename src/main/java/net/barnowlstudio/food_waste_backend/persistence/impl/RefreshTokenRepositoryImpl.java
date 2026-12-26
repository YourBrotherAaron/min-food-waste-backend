package net.barnowlstudio.food_waste_backend.persistence.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.domain.RefreshToken;
import net.barnowlstudio.food_waste_backend.mapper.RefreshTokenMapper;
import net.barnowlstudio.food_waste_backend.persistence.RefreshTokenRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.RefreshTokenDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.UserDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.entity.RefreshTokenEntity;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class RefreshTokenRepositoryImpl implements RefreshTokenRepository {
    private final RefreshTokenDBRepository refreshTokenDBRepository;
    private final UserDBRepository userDBRepository;
    private final RefreshTokenMapper refreshTokenMapper;

    @Override
    public RefreshToken save(RefreshToken refreshToken) {
        RefreshTokenEntity toSave = refreshTokenMapper.toEntity(refreshToken);
        toSave.setUser(userDBRepository.getReferenceById(refreshToken.getUserId()));

        return refreshTokenMapper.toDomain(refreshTokenDBRepository.save(toSave));
    }

    @Override
    public Optional<Long> findUserIdByTokenHash(String tokenHash) {
        return refreshTokenDBRepository.findUserIdByTokenHash(tokenHash);
    }

    @Override
    public Optional<RefreshToken> findByTokenHash(String tokenHash) {
        return refreshTokenDBRepository.findByTokenHash(tokenHash)
                .map(refreshTokenMapper::toDomain);
    }

    @Override
    public void revokeFamily(UUID familyId, Instant revokedAt) {
        refreshTokenDBRepository.revokeFamily(familyId, revokedAt);
    }

    @Override
    public void revokeAllByUserId(Long userId, Instant revokedAt) {
        refreshTokenDBRepository.revokeAllByUserId(userId, revokedAt);
    }

    @Override
    public int deleteExpiredBefore(Instant cutoff) {
        return refreshTokenDBRepository.deleteExpiredBefore(cutoff);
    }
}
