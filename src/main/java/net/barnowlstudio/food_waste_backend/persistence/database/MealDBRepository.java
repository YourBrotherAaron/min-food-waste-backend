package net.barnowlstudio.food_waste_backend.persistence.database;

import net.barnowlstudio.food_waste_backend.persistence.entity.MealEntity;
import net.barnowlstudio.food_waste_backend.persistence.entity.MealPlanEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MealDBRepository extends JpaRepository<MealPlanEntity, Long> {
    Optional<MealEntity> findByRecipeID(Long recipeId);
}
