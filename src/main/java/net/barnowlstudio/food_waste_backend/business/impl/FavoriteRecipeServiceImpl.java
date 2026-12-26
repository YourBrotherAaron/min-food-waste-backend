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
    public List<DetailedRecipe> getFavorites(Long userId) {
        if (userId == null || userId < 1) {
            throw new IllegalArgumentException("User id must be greater than 0");
        }

        return favoriteRepository.getFavorites(userId);
    }

    @Override
    public DetailedRecipe addFavorite(Long userId, Long externalRecipeId) {
        if (userId == null || userId < 1) {
            throw new IllegalArgumentException("User id must be greater than 0");
        }

        if (externalRecipeId == null || externalRecipeId < 1) {
            throw new IllegalArgumentException("External recipe id has to be a valid number");
        }

        if (favoriteRepository.isFavorited(userId, externalRecipeId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Recipe already favorited");
        }

        DetailedRecipe recipe = recipeRepository.findByExternalRecipeId(externalRecipeId);

        if (recipe == null) {
            recipe = spoonacularService.getBulkRecipesByIds(List.of(externalRecipeId)).getFirst();
        }

        return favoriteRepository.addFavorite(userId, recipe);
    }

    @Override
    public void removeFavorite(Long userId, Long externalRecipeId) {
        if (userId == null || userId < 1) {
            throw new IllegalArgumentException("User id must be greater than 0");
        }
        if (externalRecipeId == null || externalRecipeId < 1) {
            throw new IllegalArgumentException("External recipe id has to be a valid number");
        }

        if (!favoriteRepository.isFavorited(userId, externalRecipeId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Favorite not found");
        }

        favoriteRepository.removeFavorite(userId, externalRecipeId);
    }
}
