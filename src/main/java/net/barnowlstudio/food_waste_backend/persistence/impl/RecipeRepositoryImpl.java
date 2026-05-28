package net.barnowlstudio.food_waste_backend.persistence.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.mapper.MealPlanEntityMapper;
import net.barnowlstudio.food_waste_backend.persistence.RecipeRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.RecipeDBRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
public class RecipeRepositoryImpl implements RecipeRepository {
    private final RecipeDBRepository recipeDBRepository;
    private final MealPlanEntityMapper mealPlanEntityMapper;

    @Override
    @Transactional(readOnly = true)
    public DetailedRecipe findByExternalRecipeId(Long externalId) {
        return recipeDBRepository.findByExternalRecipeId(externalId)
                .map(mealPlanEntityMapper::toDomain)
                .orElse(null);
    }
}
