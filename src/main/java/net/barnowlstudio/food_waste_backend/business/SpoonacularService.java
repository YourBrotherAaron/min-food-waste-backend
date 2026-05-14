package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.domain.Recipe;

import java.util.List;

public interface SpoonacularService {
    List<Recipe> getRecipes();

    List<Recipe> getRecipesByName(String name);

    Recipe getRecipeById(long recipeId);

    List<DetailedRecipe> getBulkRecipesByIds(List<Long> recipeIds);
}
