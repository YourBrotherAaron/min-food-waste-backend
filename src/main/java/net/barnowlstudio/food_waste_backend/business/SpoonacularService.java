package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.domain.Recipe;
import net.barnowlstudio.food_waste_backend.domain.Taste;

import java.util.List;

public interface SpoonacularService {
    List<Recipe> getRandomRecipes(Taste taste, int number);

    /** Most liked first, skipping the first {@code offset} recipes. */
    List<Recipe> getPopularRecipes(Taste taste, int offset, int number);

    List<Recipe> getRecipesByName(String name, Taste taste, int number);

    Recipe getRecipeById(long recipeId);

    List<DetailedRecipe> getBulkRecipesByIds(List<Long> recipeIds);
}
