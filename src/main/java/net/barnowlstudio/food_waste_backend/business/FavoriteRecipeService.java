package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;

import java.util.List;

public interface FavoriteRecipeService {
    List<DetailedRecipe> getFavorites(String email);
    DetailedRecipe addFavorite(String email, Long externalRecipeId);
    void removeFavorite(String email, Long externalRecipeId);
}
