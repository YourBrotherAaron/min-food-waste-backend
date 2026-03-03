package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.dto.response.PagedRecipesResponse;
import net.barnowlstudio.food_waste_backend.dto.response.RandomRecipesResponse;
import net.barnowlstudio.food_waste_backend.dto.response.RecipeResponse;

public interface ISpoonacularService {
    PagedRecipesResponse getRecipes(int offset);

    RecipeResponse getRecipeById(long recipeId);
}
