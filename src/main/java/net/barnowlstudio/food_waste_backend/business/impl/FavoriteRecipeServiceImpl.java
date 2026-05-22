package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.FavoriteRecipeService;
import net.barnowlstudio.food_waste_backend.business.SpoonacularService;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.persistence.FavoriteRepository;
import net.barnowlstudio.food_waste_backend.persistence.RecipeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteRecipeServiceImpl implements FavoriteRecipeService {
    private final FavoriteRepository favoriteRepository;
    private final RecipeRepository recipeRepository;
    private final SpoonacularService spoonacularService;

    @Override
    public List<DetailedRecipe> getFavorites(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be blank");
        }

        return favoriteRepository.getFavorites(email);
    }

    @Override
    public DetailedRecipe addFavorite(String email, Long externalRecipeId) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be blank");
        }

        if (externalRecipeId == null || externalRecipeId < 1) {
            throw new IllegalArgumentException("External recipe id has to be a valid number");
        }

        if (favoriteRepository.isFavorited(email, externalRecipeId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Recipe already favorited");
        }

        DetailedRecipe recipe = recipeRepository.findByExternalRecipeId(externalRecipeId);

        if (recipe == null) {
            recipe = spoonacularService.getBulkRecipesByIds(List.of(externalRecipeId)).getFirst();
        }

        return favoriteRepository.addFavorite(email, recipe);
    }

    @Override
    public void removeFavorite(String email, Long externalRecipeId) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be blank");
        }
        if (externalRecipeId == null || externalRecipeId < 1) {
            throw new IllegalArgumentException("External recipe id has to be a valid number");
        }

        if (!favoriteRepository.isFavorited(email, externalRecipeId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Favorite not found");
        }

        favoriteRepository.removeFavorite(email, externalRecipeId);
    }
}
