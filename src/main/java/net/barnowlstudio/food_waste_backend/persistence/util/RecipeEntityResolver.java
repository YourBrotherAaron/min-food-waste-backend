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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

        // Use LinkedHashMap keyed by ingredient id to drop duplicate (recipe, ingredient) pairs
        // that arise when Spoonacular returns the same ingredient more than once for a recipe.
        Map<Long, RecipeIngredientEntity> ingredientMap = new LinkedHashMap<>();
        for (Ingredient ingredient : recipe.getIngredients()) {
            IngredientEntity ingredientEntity = findOrCreateIngredientEntity(ingredient);
            ingredientMap.putIfAbsent(ingredientEntity.getId(), RecipeIngredientEntity.builder()
                    .recipe(recipeEntity)
                    .ingredient(ingredientEntity)
                    .amount(ingredient.getAmount())
                    .unit(ingredient.getUnit())
                    .build());
        }
        List<RecipeIngredientEntity> ingredients = List.copyOf(ingredientMap.values());

        recipeEntity.setInstructions(instructions);
        recipeEntity.setIngredients(ingredients);

        return recipeEntity;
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
        return name == null ? null : name.trim().toLowerCase();
    }
}
