package net.barnowlstudio.food_waste_backend.persistence;

import net.barnowlstudio.food_waste_backend.domain.Taste;

import java.util.Optional;

public interface TasteRepository {
    Optional<Taste> findByUserId(Long userId);
    Taste save(Long userId, Taste taste);
}
