package net.barnowlstudio.food_waste_backend.persistence.database;

import net.barnowlstudio.food_waste_backend.persistence.entity.MealEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MealDBRepository extends JpaRepository<MealEntity, Long> {
    Optional<MealEntity> findByRecipeId(Long recipeId);
}
