package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.FavoriteRecipeService;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteRecipeServiceImpl implements FavoriteRecipeService {
    private final FavoriteRecipeService favoriteRecipeService;

    @Override
    public List<DetailedRecipe> getFavorites(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be blank");
        }

        return favoriteRecipeService.getFavorites(email);
    }

    @Override
    public DetailedRecipe addFavorite(String email, Long externalRecipeId) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be blank");
        }

        if (externalRecipeId == null || externalRecipeId <= 1) {
            throw new IllegalArgumentException("External recipe id has to be a valid number");
        }

        return favoriteRecipeService.addFavorite(email, externalRecipeId);
    }

    @Override
    public void removeFavorite(String email, Long externalRecipeId) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be blank");
        }
        if (externalRecipeId == null || externalRecipeId <= 1) {
            throw new IllegalArgumentException("External recipe id has to be a valid number");
        }

        favoriteRecipeService.removeFavorite(email, externalRecipeId);
    }
}
