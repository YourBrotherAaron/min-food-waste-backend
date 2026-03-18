package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.dto.response.recipes.DetailedRecipeResponse;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.PagedRecipesResponse;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.RecipeResponse;

import java.util.List;

public interface ISpoonacularService {
    PagedRecipesResponse getRecipes(int offset);

    RecipeResponse getRecipeById(long recipeId);

    List<DetailedRecipeResponse> getBulkRecipesByIds(List<Long> recipeIds);
}
