package net.barnowlstudio.food_waste_backend.persistence.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.domain.Ingredient;
import net.barnowlstudio.food_waste_backend.mapper.MealPlanEntityMapper;
import net.barnowlstudio.food_waste_backend.persistence.RecipeRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.RecipeDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.entity.RecipeIngredientEntity;
import net.barnowlstudio.food_waste_backend.persistence.util.RecipeEntityResolver;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class RecipeRepositoryImpl implements RecipeRepository {
    private final RecipeDBRepository recipeDBRepository;
    private final MealPlanEntityMapper mealPlanEntityMapper;
    private final RecipeEntityResolver recipeEntityResolver;

    @Override
    @Transactional(readOnly = true)
    public DetailedRecipe findByExternalRecipeId(Long externalId) {
        return recipeDBRepository.findByExternalRecipeId(externalId)
                .map(mealPlanEntityMapper::toDomain)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> findIdsWithoutMetricAmounts() {
        return recipeDBRepository.findIdsWithoutMetricAmounts();
    }

    @Override
    @Transactional
    public void replaceIngredients(Long externalId, List<Ingredient> ingredients) {
        recipeDBRepository.findByExternalRecipeId(externalId).ifPresent(recipe -> {
            List<RecipeIngredientEntity> replacements = recipeEntityResolver.buildIngredients(ingredients, recipe);
            recipe.getIngredients().clear();
            recipe.getIngredients().addAll(replacements);
        });
    }

    @Override
    @Transactional
    public void useSameAmountsAsMetric(Long externalId) {
        recipeDBRepository.findByExternalRecipeId(externalId).ifPresent(recipe ->
                recipe.getIngredients().forEach(ingredient -> {
                    ingredient.setMetricAmount(ingredient.getAmount());
                    ingredient.setMetricUnit(ingredient.getUnit());
                }));
    }
}
