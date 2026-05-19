package net.barnowlstudio.food_waste_backend.persistence;

import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.persistence.entity.DetailedRecipeEntity;

public interface RecipeRepository {
    DetailedRecipe findByExternalRecipeId(Long externalId);
}
