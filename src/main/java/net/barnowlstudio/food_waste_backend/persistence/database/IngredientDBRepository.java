package net.barnowlstudio.food_waste_backend.persistence.database;

import net.barnowlstudio.food_waste_backend.persistence.entity.IngredientEntity;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface IngredientDBRepository extends CrudRepository<IngredientEntity, Long> {
    Optional<IngredientEntity> findByNormalizedName(String normalizedName);
}
