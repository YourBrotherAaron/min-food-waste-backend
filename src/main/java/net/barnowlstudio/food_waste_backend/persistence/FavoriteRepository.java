package net.barnowlstudio.food_waste_backend.persistence;

import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;

import java.util.List;

public interface FavoriteRepository {
    List<DetailedRecipe> getFavorites(Long userId);
    boolean isFavorited(Long userId, Long externalRecipeId);
    DetailedRecipe addFavorite(Long userId, DetailedRecipe recipe);
    void removeFavorite(Long userId, Long externalRecipeId);
}
