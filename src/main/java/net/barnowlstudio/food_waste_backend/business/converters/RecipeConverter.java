package net.barnowlstudio.food_waste_backend.business.converters;

import net.barnowlstudio.food_waste_backend.domain.Recipe;
import net.barnowlstudio.food_waste_backend.dto.external.SpoonacularRecipeResponse;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.RecipeResponse;

public class RecipeConverter {
    private RecipeConverter() {}

    public static Recipe toDomain(SpoonacularRecipeResponse spoonacularRecipe){
        return Recipe.builder()
                .id(spoonacularRecipe.getId())
                .title(spoonacularRecipe.getTitle())
                .imageUrl(spoonacularRecipe.getImage())
                .readyInMinutes(spoonacularRecipe.getReadyInMinutes())
                .servings(spoonacularRecipe.getServings())
                .summary(spoonacularRecipe.getSummary())
                .healthScore(spoonacularRecipe.getHealthScore())
                .build();
    }

    public static RecipeResponse toResponse(Recipe recipe){
        return RecipeResponse.builder()
                .id(recipe.getId())
                .title(recipe.getTitle())
                .imageUrl(recipe.getImageUrl())
                .readyInMinutes(recipe.getReadyInMinutes())
                .servings(recipe.getServings())
                .summary(recipe.getSummary())
                .healthScore(recipe.getHealthScore())
                .build();
    }
}
