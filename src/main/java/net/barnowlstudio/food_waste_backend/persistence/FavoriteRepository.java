package net.barnowlstudio.food_waste_backend.persistence;

import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;

import java.util.List;

public interface FavoriteRepository {
    List<DetailedRecipe> getFavorites(String email);
    boolean isFavorited(String email, Long externalRecipeId);
    DetailedRecipe addFavorite(String email, DetailedRecipe recipe);
    void removeFavorite(String email, Long externalRecipeId);
}
