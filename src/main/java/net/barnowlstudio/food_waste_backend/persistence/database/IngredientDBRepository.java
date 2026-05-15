package net.barnowlstudio.food_waste_backend.persistence.database;

import net.barnowlstudio.food_waste_backend.persistence.entity.IngredientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IngredientDBRepository extends JpaRepository<IngredientEntity, Long> {
    Optional<IngredientEntity> findByNormalizedName(String normalizedName);
}
