package net.barnowlstudio.food_waste_backend.persistence.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.domain.*;
import net.barnowlstudio.food_waste_backend.persistence.MealPlanRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.IngredientDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.MealPlanDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.RecipeDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.UserDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.entity.*;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class MealPlanRepositoryImpl implements MealPlanRepository {
    private final MealPlanDBRepository mealPlanDBRepository;
    private final RecipeDBRepository recipeDBRepository;
    private final IngredientDBRepository ingredientDBRepository;
    private final UserDBRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<MealPlan> getUserMealPlans(String email) {
        UserEntity foundUser = userRepository.findByEmail(email)
                .orElseThrow(() -> UserNotFoundException.byEmail(email));

        List<MealPlanEntity> retrievedMealPlans = mealPlanDBRepository.findByUser_Id(foundUser.getId());

        return retrievedMealPlans.stream()
                .map(this::mapToDomain)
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
        return mapToDomain(retrievedMealPlan);
    }

    @Override
    @Transactional
    public MealPlan addMealPlanToUser(String email, MealPlan request) {
        UserEntity foundUser = userRepository.findByEmail(email)
                .orElseThrow(() -> UserNotFoundException.byEmail(email));

        List<DetailedRecipeEntity> resolvedMeals = request.getMeals()
                .stream()
                .map(this::findOrCreateDetailedRecipeEntity)
                .toList();

        MealPlanEntity mealPlanToSave = MealPlanEntity.builder()
                .name(request.getName())
                .createdAt(request.getCreatedAt())
                .user(foundUser)
                .recipes(resolvedMeals)
                .build();

        MealPlanEntity saved = mealPlanDBRepository.save(mealPlanToSave);
        return mapToDomain(saved);
    }

    private MealPlan mapToDomain(MealPlanEntity mealPlanEntity) {
        return MealPlan.builder()
                .id(mealPlanEntity.getId())
                .name(mealPlanEntity.getName())
                .createdAt(mealPlanEntity.getCreatedAt())
                .meals(mealPlanEntity.getRecipes()
                        .stream()
                        .map(this::mapDetailedRecipesToDomain)
                        .toList())
                .build();
    }

    private DetailedRecipe mapDetailedRecipesToDomain(DetailedRecipeEntity entity) {
        return DetailedRecipe.builder()
                .id(entity.getId())
                .externalId(entity.getExternalRecipeId())
                .imageUrl(entity.getImageUrl())
                .title(entity.getTitle())
                .readyInMinutes(entity.getReadyInMinutes())
                .servings(entity.getServings())
                .summary(entity.getSummary())
                .instructions(entity.getInstructions()
                        .stream()
                        .map(this::mapInstructionToDomain)
                        .toList()
                )
                .ingredients(entity.getIngredients()
                        .stream()
                        .map(this::mapRecipeIngredientToDomain)
                        .toList()
                )
                .build();
    }

    private Instruction mapInstructionToDomain(InstructionEntity instructionEntity) {
        return Instruction.builder()
                .id(instructionEntity.getId())
                .stepNumber(instructionEntity.getStepNumber())
                .step(instructionEntity.getStep())
                .build();
    }

    private Ingredient mapRecipeIngredientToDomain(RecipeIngredientEntity recipeIngredientEntity) {
        IngredientEntity ingredientEntity = recipeIngredientEntity.getIngredient();

        return Ingredient.builder()
                .id(ingredientEntity.getId())
                .name(ingredientEntity.getName())
                .amount(recipeIngredientEntity.getAmount())
                .unit(recipeIngredientEntity.getUnit())
                .build();
    }

    private DetailedRecipeEntity findOrCreateDetailedRecipeEntity(DetailedRecipe recipe) {
        return recipeDBRepository.findByExternalRecipeId(recipe.getExternalId())
                .orElseGet(() -> recipeDBRepository.save(
                        mapDetailedRecipeToEntity(recipe)
                ));
    }

    private DetailedRecipeEntity mapDetailedRecipeToEntity(DetailedRecipe recipe) {
        DetailedRecipeEntity recipeEntity = DetailedRecipeEntity.builder()
                .externalRecipeId(recipe.getExternalId())
                .imageUrl(recipe.getImageUrl())
                .title(recipe.getTitle())
                .readyInMinutes(recipe.getReadyInMinutes())
                .servings(recipe.getServings())
                .summary(recipe.getSummary())
                .build();

        List<InstructionEntity> instructionEntities = recipe.getInstructions().stream()
                .map(instruction -> mapInstructionToEntity(instruction, recipeEntity))
                .toList();

        List<RecipeIngredientEntity> recipeIngredientEntities = recipe.getIngredients().stream()
                .map(ingredient -> mapRecipeIngredientToEntity(ingredient, recipeEntity))
                .toList();

        recipeEntity.setInstructions(instructionEntities);
        recipeEntity.setIngredients(recipeIngredientEntities);

        return recipeEntity;
    }

    private InstructionEntity mapInstructionToEntity(
            Instruction instruction,
            DetailedRecipeEntity recipeEntity
    ) {
        return InstructionEntity.builder()
                .recipe(recipeEntity)
                .stepNumber(instruction.getStepNumber())
                .step(instruction.getStep())
                .build();
    }

    private RecipeIngredientEntity mapRecipeIngredientToEntity(
            Ingredient ingredient,
            DetailedRecipeEntity recipeEntity
    ) {
        IngredientEntity ingredientEntity = findOrCreateIngredientEntity(ingredient);

        return RecipeIngredientEntity.builder()
                .recipe(recipeEntity)
                .ingredient(ingredientEntity)
                .amount(ingredient.getAmount())
                .unit(ingredient.getUnit())
                .build();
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