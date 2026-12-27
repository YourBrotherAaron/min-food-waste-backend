package net.barnowlstudio.food_waste_backend.persistence.database;

import net.barnowlstudio.food_waste_backend.persistence.entity.DetailedRecipeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RecipeDBRepository extends JpaRepository<DetailedRecipeEntity, Long> {
    Optional<DetailedRecipeEntity> findByExternalRecipeId(Long externalRecipeId);

    // An ingredient without any amount has nothing to convert
    @Query("""
            SELECT DISTINCT ingredient.recipe.externalRecipeId FROM RecipeIngredientEntity ingredient
            WHERE ingredient.metricAmount IS NULL AND ingredient.amount IS NOT NULL
            """)
    List<Long> findIdsWithoutMetricAmounts();
}
