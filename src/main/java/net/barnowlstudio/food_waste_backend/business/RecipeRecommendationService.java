package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.domain.Recipe;

import java.util.List;

public interface RecipeRecommendationService {
    /** One list for a whole visit: recipes that match the user's taste, with some popular surprises in between. */
    List<Recipe> getRecipes(Long userId);

    /** Leaves out what the user can't or won't eat, but searches in every cuisine. */
    List<Recipe> searchRecipes(Long userId, String name);
}
