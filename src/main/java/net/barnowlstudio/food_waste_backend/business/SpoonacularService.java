package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.dto.response.recipes.DetailedRecipeResponse;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.RecipeResponse;

import java.util.List;

public interface SpoonacularService {
    List<RecipeResponse> getRecipes();

    RecipeResponse getRecipeById(long recipeId);

    List<DetailedRecipeResponse> getBulkRecipesByIds(List<Long> recipeIds);

    List<RecipeResponse> getRecipesByName(String name);
}
