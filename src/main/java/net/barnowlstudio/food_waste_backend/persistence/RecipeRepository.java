package net.barnowlstudio.food_waste_backend.persistence;

import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;

public interface RecipeRepository {
    DetailedRecipe findByExternalRecipeId(Long externalId);
}
