package net.barnowlstudio.food_waste_backend.persistence.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.domain.Taste;
import net.barnowlstudio.food_waste_backend.mapper.TasteMapper;
import net.barnowlstudio.food_waste_backend.persistence.TasteRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.TasteDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.entity.TasteEntity;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class TasteRepositoryImpl implements TasteRepository {
    private final TasteDBRepository tasteDBRepository;
    private final TasteMapper tasteMapper;

    @Override
    public Optional<Taste> findByUserId(Long userId) {
        return tasteDBRepository.findById(userId).map(tasteMapper::toDomain);
    }

    @Override
    public Taste save(Long userId, Taste taste) {
        // Keeps the moment the user gave permission, also when they change something else later
        Instant consentAt = !taste.allergyConsent() ? null : tasteDBRepository.findById(userId)
                .map(TasteEntity::getAllergyConsentAt)
                .orElseGet(Instant::now);

        return tasteMapper.toDomain(tasteDBRepository.save(tasteMapper.toEntity(userId, taste, consentAt)));
    }
}
