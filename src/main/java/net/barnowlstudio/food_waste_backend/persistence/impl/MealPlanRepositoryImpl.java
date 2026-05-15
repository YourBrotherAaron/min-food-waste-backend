package net.barnowlstudio.food_waste_backend.persistence.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.domain.*;
import net.barnowlstudio.food_waste_backend.mapper.MealPlanEntityMapper;
import net.barnowlstudio.food_waste_backend.persistence.MealPlanRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.IngredientDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.MealPlanDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.RecipeDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.UserDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.entity.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

@Repository
@RequiredArgsConstructor
public class MealPlanRepositoryImpl implements MealPlanRepository {
    private final MealPlanDBRepository mealPlanDBRepository;
    private final RecipeDBRepository recipeDBRepository;
    private final IngredientDBRepository ingredientDBRepository;
    private final UserDBRepository userRepository;
    private final MealPlanEntityMapper mapper;

    @Override
    @Transactional
    public MealPlan save(String email, MealPlan mealPlan) {
        UserEntity foundUser = userRepository.findByEmail(email)
                .orElseThrow(() -> UserNotFoundException.byEmail(email));

        MealPlanEntity response = mealPlanDBRepository.save(MealPlanEntity.builder()
                .id(mealPlan.getId())
                .name(mealPlan.getName())
                .lastOpened(mealPlan.getLastOpened())
                .createdAt(mealPlan.getCreatedAt())
                .user(foundUser)
                .recipes(
                        mealPlan.getMeals()
                                .stream()
                                .map(this::findOrCreateDetailedRecipeEntity)
                                .toList()
                )
                .build());

        return mapper.toDomain(response);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MealPlan> getUserMealPlans(String email) {
        UserEntity foundUser = userRepository.findByEmail(email)
                .orElseThrow(() -> UserNotFoundException.byEmail(email));

        return mealPlanDBRepository.findByUser_Id(foundUser.getId())
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MealPlan findByIdAndUserEmail(Long mealPlanId, String userEmail) {
        UserEntity foundUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> UserNotFoundException.byEmail(userEmail));

        MealPlanEntity retrievedMealPlan = mealPlanDBRepository
                .findByIdAndUserId(mealPlanId, foundUser.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Meal plan not found"
                ));

        return mapper.toDomain(retrievedMealPlan);
    }

    @Override
    @Transactional
    public MealPlan addMealPlanToUser(String email, MealPlan request) {
        UserEntity foundUser = userRepository.findByEmail(email)
                .orElseThrow(() -> UserNotFoundException.byEmail(email));

        List<Long> recipeIds = request.getMeals().stream()
                .map(DetailedRecipe::getExternalId)
                .toList();
        System.out.println("[addMealPlanToUser] Processing recipe IDs: " + recipeIds);

        List<DetailedRecipeEntity> resolvedMeals = request.getMeals()
                .stream()
                .map(this::findOrCreateDetailedRecipeEntity)
                .toList();

        MealPlanEntity saved = mealPlanDBRepository.save(MealPlanEntity.builder()
                .name(request.getName())
                .lastOpened(request.getLastOpened())
                .createdAt(request.getCreatedAt())
                .user(foundUser)
                .recipes(resolvedMeals)
                .build());

        return mapper.toDomain(saved);
    }

    // --- findOrCreate (must stay here — hits the database) ---

    private DetailedRecipeEntity findOrCreateDetailedRecipeEntity(DetailedRecipe recipe) {
        return recipeDBRepository.findByExternalRecipeId(recipe.getExternalId())
                .orElseGet(() -> recipeDBRepository.save(buildDetailedRecipeEntity(recipe)));
    }

    private DetailedRecipeEntity buildDetailedRecipeEntity(DetailedRecipe recipe) {
        DetailedRecipeEntity recipeEntity = mapper.toEntity(recipe);

        List<InstructionEntity> instructions = recipe.getInstructions().stream()
                .map(instruction -> {
                    InstructionEntity entity = mapper.toEntity(instruction);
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