package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;

import java.util.List;

public interface FavoriteRecipeService {
    List<DetailedRecipe> getFavorites(Long userId);
    DetailedRecipe addFavorite(Long userId, Long externalRecipeId);
    void removeFavorite(Long userId, Long externalRecipeId);
}
