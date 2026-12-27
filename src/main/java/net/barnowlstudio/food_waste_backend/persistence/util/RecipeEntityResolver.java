package net.barnowlstudio.food_waste_backend.persistence.util;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.domain.Ingredient;
import net.barnowlstudio.food_waste_backend.mapper.MealPlanEntityMapper;
import net.barnowlstudio.food_waste_backend.persistence.database.IngredientDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.RecipeDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.entity.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class RecipeEntityResolver {

    private final RecipeDBRepository recipeDBRepository;
    private final IngredientDBRepository ingredientDBRepository;
    private final MealPlanEntityMapper mealPlanEntityMapper;

    @Transactional
    public DetailedRecipeEntity findOrCreate(DetailedRecipe recipe) {
        return recipeDBRepository.findByExternalRecipeId(recipe.getExternalId())
                .orElseGet(() -> recipeDBRepository.save(buildDetailedRecipeEntity(recipe)));
    }

    private DetailedRecipeEntity buildDetailedRecipeEntity(DetailedRecipe recipe) {
        DetailedRecipeEntity recipeEntity = mealPlanEntityMapper.toEntity(recipe);

        List<InstructionEntity> instructions = recipe.getInstructions().stream()
                .map(instruction -> {
                    InstructionEntity entity = mealPlanEntityMapper.toEntity(instruction);
                    entity.setRecipe(recipeEntity); // back-reference MapStruct can't set
                    return entity;
                })
                .toList();

        List<RecipeIngredientEntity> ingredients = buildIngredients(recipe.getIngredients(), recipeEntity);

        recipeEntity.setInstructions(instructions);
        recipeEntity.setIngredients(ingredients);

        return recipeEntity;
    }

    /** The rows are not saved yet. An ingredient that is in the recipe twice also gets two rows. */
    public List<RecipeIngredientEntity> buildIngredients(List<Ingredient> ingredients, DetailedRecipeEntity recipe) {
        return ingredients.stream()
                .map(ingredient -> RecipeIngredientEntity.builder()
                        .recipe(recipe)
                        .ingredient(findOrCreateIngredientEntity(ingredient))
                        .amount(ingredient.getAmount())
                        .unit(ingredient.getUnit())
                        .metricAmount(ingredient.getMetricAmount())
                        .metricUnit(ingredient.getMetricUnit())
                        .build())
                .toList();
    }

    private IngredientEntity findOrCreateIngredientEntity(Ingredient ingredient) {
        String normalizedName = normalizeIngredientName(ingredient.getName());

        return ingredientDBRepository.findByNormalizedName(normalizedName)
                .orElseGet(() -> ingredientDBRepository.save(
                        IngredientEntity.builder()
                                .name(ingredient.getName())
                                .normalizedName(normalizedName)
                                .build()
                ));
    }

    private String normalizeIngredientName(String name) {
        return name.trim().toLowerCase();
    }
}
