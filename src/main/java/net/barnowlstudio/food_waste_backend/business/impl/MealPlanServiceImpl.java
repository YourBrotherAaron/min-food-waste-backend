package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.business.MealPlanService;
import net.barnowlstudio.food_waste_backend.business.SpoonacularService;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.domain.MealPlan;
import net.barnowlstudio.food_waste_backend.persistence.MealPlanRepository;
import net.barnowlstudio.food_waste_backend.persistence.RecipeRepository;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class MealPlanServiceImpl implements MealPlanService {
    private final SpoonacularService spoonacularService;
    private final MealPlanRepository mealPlanRepository;
    private final UserRepository userRepository;
    private final RecipeRepository recipeRepository;

    @Override
    public List<MealPlan> getUserMealPlans(Long userId) {
        if (userId == null || userId < 1) {
            throw new IllegalArgumentException("User id must be greater than 0");
        }

        userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        return mealPlanRepository.getUserMealPlans(userId);
    }

    @Override
    public MealPlan getUserMealPlanById(Long userId, Long mealPlanId) {
        if (userId == null || userId < 1) {
            throw new IllegalArgumentException("User id must be greater than 0");
        }

        if (mealPlanId == null || mealPlanId < 1) {
            throw new IllegalArgumentException("Meal plan id must be greater than 0");
        }

        MealPlan retrieved = mealPlanRepository.findByIdAndUserId(mealPlanId, userId);

        return mealPlanRepository.save(
                userId,
                MealPlan.builder()
                        .id(retrieved.getId())
                        .name(retrieved.getName())
                        .lastOpened(LocalDateTime.now())
                        .createdAt(retrieved.getCreatedAt())
                        .meals(retrieved.getMeals())
                        .build()
        );
    }

    @Override
    public MealPlan addMealPlanToUser(Long userId, String mealPlanName, List<Long> externalRecipeIds) {
        if (userId == null || userId < 1) {
            throw new IllegalArgumentException("User id must be greater than 0");
        }
        if (mealPlanName == null || mealPlanName.isBlank()) {
            throw new IllegalArgumentException("Meal plan name cannot be blank");
        }
        if (externalRecipeIds == null || externalRecipeIds.isEmpty()) {
            throw new IllegalArgumentException("External recipe ids cannot be empty");
        }

        List<DetailedRecipe> cachedRecipes = externalRecipeIds.stream()
                .map(recipeRepository::findByExternalRecipeId)
                .filter(Objects::nonNull)
                .toList();

        List<Long> cachedIds = cachedRecipes.stream()
                .map(DetailedRecipe::getExternalId)
                .toList();

        List<Long> missingIds = externalRecipeIds.stream()
                .filter(id -> !cachedIds.contains(id))
                .toList();

        List<DetailedRecipe> fetchedRecipes = missingIds.isEmpty()
                ? List.of()
                : spoonacularService.getBulkRecipesByIds(missingIds);

        List<DetailedRecipe> allRecipes = new ArrayList<>();
        allRecipes.addAll(cachedRecipes);
        allRecipes.addAll(fetchedRecipes);

        MealPlan toSave = MealPlan.builder()
                .name(mealPlanName)
                .createdAt(LocalDateTime.now())
                .lastOpened(LocalDateTime.now())
                .meals(allRecipes)
                .build();

        return mealPlanRepository.addMealPlanToUser(userId, toSave);
    }

    @Override
    public void updateMealPlan(Long userId, Long mealPlanId, String newName) {

        if (userId == null || userId < 1) {
            throw new IllegalArgumentException("User id must be greater than 0");
        }

        if (mealPlanId == null || mealPlanId < 1) {
            throw new IllegalArgumentException("Meal plan id must be greater than 0");
        }

        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("New name cannot be blank");
        }

        MealPlan toUpdate = mealPlanRepository.findByIdAndUserId(mealPlanId, userId);

        if (!newName.equals(toUpdate.getName())) {
            MealPlan toSave = MealPlan.builder()
                    .id(toUpdate.getId())
                    .name(newName)
                    .lastOpened(toUpdate.getLastOpened())
                    .createdAt(toUpdate.getCreatedAt())
                    .meals(toUpdate.getMeals())
                    .build();

            mealPlanRepository.save(userId, toSave);
        }
    }
}
