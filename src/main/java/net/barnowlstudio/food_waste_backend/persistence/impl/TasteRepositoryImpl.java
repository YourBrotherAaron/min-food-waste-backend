package net.barnowlstudio.food_waste_backend.persistence.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.domain.Taste;
import net.barnowlstudio.food_waste_backend.mapper.TasteMapper;
import net.barnowlstudio.food_waste_backend.persistence.TasteRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.TasteDBRepository;
import org.springframework.stereotype.Repository;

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
        return tasteMapper.toDomain(tasteDBRepository.save(tasteMapper.toEntity(userId, taste)));
    }
}
