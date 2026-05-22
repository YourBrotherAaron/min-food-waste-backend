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
    public List<DetailedRecipe> getFavorites(String email) {
        return favoriteRecipeDBRepository.findByUser_Email(email)
                .stream()
                .map(favorite -> mealPlanEntityMapper.toDomain(favorite.getRecipe()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isFavorited(String email, Long externalRecipeId) {
        return favoriteRecipeDBRepository.existsByUser_EmailAndRecipe_ExternalRecipeId(email, externalRecipeId);
    }

    @Override
    @Transactional
    public DetailedRecipe addFavorite(String email, DetailedRecipe recipe) {
        UserEntity foundUser = userDBRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));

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
    public void removeFavorite(String email, Long externalRecipeId) {
        favoriteRecipeDBRepository.deleteByUser_EmailAndRecipe_ExternalRecipeId(email, externalRecipeId);
    }

}
