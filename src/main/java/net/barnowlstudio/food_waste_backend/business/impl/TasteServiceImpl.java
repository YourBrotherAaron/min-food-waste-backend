package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.TasteService;
import net.barnowlstudio.food_waste_backend.domain.Taste;
import net.barnowlstudio.food_waste_backend.persistence.TasteRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TasteServiceImpl implements TasteService {
    private final TasteRepository tasteRepository;

    @Override
    public Taste getTaste(Long userId) {
        return tasteRepository.findByUserId(userId).orElse(Taste.EMPTY);
    }

    @Override
    public Taste saveTaste(Long userId, Taste taste) {
        return tasteRepository.save(userId, taste.withoutUnusedConsent());
    }
}
