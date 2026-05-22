package net.barnowlstudio.food_waste_backend.persistence.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.domain.Ingredient;
import net.barnowlstudio.food_waste_backend.mapper.MealPlanEntityMapper;
import net.barnowlstudio.food_waste_backend.persistence.FavoriteRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.FavoriteRecipeDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.IngredientDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.RecipeDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.UserDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.entity.*;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class FavoriteRepositoryImpl implements FavoriteRepository {

    private final FavoriteRecipeDBRepository favoriteRecipeDBRepository;
    private final RecipeDBRepository recipeDBRepository;
    private final IngredientDBRepository ingredientDBRepository;
    private final UserDBRepository userDBRepository;
    private final MealPlanEntityMapper mealPlanEntityMapper;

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

        DetailedRecipeEntity recipeEntity = findOrCreateDetailedRecipeEntity(recipe);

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

    private DetailedRecipeEntity findOrCreateDetailedRecipeEntity(DetailedRecipe recipe) {
        return recipeDBRepository.findByExternalRecipeId(recipe.getExternalId())
                .orElseGet(() -> recipeDBRepository.save(buildDetailedRecipeEntity(recipe)));
    }

    private DetailedRecipeEntity buildDetailedRecipeEntity(DetailedRecipe recipe) {
        DetailedRecipeEntity recipeEntity = mealPlanEntityMapper.toEntity(recipe);

        List<InstructionEntity> instructions = recipe.getInstructions().stream()
                .map(instruction -> {
                    InstructionEntity entity = mealPlanEntityMapper.toEntity(instruction);
                    entity.setRecipe(recipeEntity); // back-reference MapStruct can't set
                    return entity;
                })
                .toList();

        // Use LinkedHashMap keyed by ingredient id to drop duplicate (recipe, ingredient) pairs
        // that arise when Spoonacular returns the same ingredient more than once for a recipe.
        Map<Long, RecipeIngredientEntity> ingredientMap = new LinkedHashMap<>();
        for (Ingredient ingredient : recipe.getIngredients()) {
            IngredientEntity ingredientEntity = findOrCreateIngredientEntity(ingredient);
            ingredientMap.putIfAbsent(ingredientEntity.getId(), RecipeIngredientEntity.builder()
                    .recipe(recipeEntity)
                    .ingredient(ingredientEntity)
                    .amount(ingredient.getAmount())
                    .unit(ingredient.getUnit())
                    .build());
        }
        List<RecipeIngredientEntity> ingredients = List.copyOf(ingredientMap.values());

        recipeEntity.setInstructions(instructions);
        recipeEntity.setIngredients(ingredients);

        return recipeEntity;
    }

    private IngredientEntity findOrCreateIngredientEntity(Ingredient ingredient) {
        String normalizedName = normalizeIngredientName(ingredient.getName());

        return ingredientDBRepository.findByNormalizedName(normalizedName)
                .orElseGet(() -> ingredientDBRepository.save(
                        IngredientEntity.builder()
                                .name(ingredient.getName())
                                .normalizedName(normalizedName)
                                .build()
                ));
    }

    private String normalizeIngredientName(String name) {
        return name == null ? null : name.trim().toLowerCase();
    }
}
