package net.barnowlstudio.food_waste_backend.persistence.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.mapper.MealPlanEntityMapper;
import net.barnowlstudio.food_waste_backend.persistence.FavoriteRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.FavoriteRecipeDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.UserDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.entity.*;
import net.barnowlstudio.food_waste_backend.persistence.util.RecipeEntityResolver;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class FavoriteRepositoryImpl implements FavoriteRepository {

    private final FavoriteRecipeDBRepository favoriteRecipeDBRepository;
    private final UserDBRepository userDBRepository;
    private final MealPlanEntityMapper mealPlanEntityMapper;
    private final RecipeEntityResolver recipeEntityResolver;

    @Override
    @Transactional(readOnly = true)
    public List<DetailedRecipe> getFavorites(Long userId) {
        return favoriteRecipeDBRepository.findByUser_Id(userId)
                .stream()
                .map(favorite -> mealPlanEntityMapper.toDomain(favorite.getRecipe()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isFavorited(Long userId, Long externalRecipeId) {
        return favoriteRecipeDBRepository.existsByUser_IdAndRecipe_ExternalRecipeId(userId, externalRecipeId);
    }

    @Override
    @Transactional
    public DetailedRecipe addFavorite(Long userId, DetailedRecipe recipe) {
        UserEntity foundUser = userDBRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        DetailedRecipeEntity recipeEntity = recipeEntityResolver.findOrCreate(recipe);

        favoriteRecipeDBRepository.save(
                UserFavoriteRecipeEntity.builder()
                        .user(foundUser)
                        .recipe(recipeEntity)
                        .favoritedAt(LocalDateTime.now())
                        .build()
        );

        return mealPlanEntityMapper.toDomain(recipeEntity);
    }

    @Override
    @Transactional
    public void removeFavorite(Long userId, Long externalRecipeId) {
        favoriteRecipeDBRepository.deleteByUser_IdAndRecipe_ExternalRecipeId(userId, externalRecipeId);
    }

}
