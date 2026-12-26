package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.domain.MealPlan;

import java.util.List;

public interface MealPlanService {
    List<MealPlan> getUserMealPlans(Long userId);
    MealPlan getUserMealPlanById(Long userId, Long mealPlanId);
    MealPlan addMealPlanToUser(Long userId, String mealPlanName, List<Long> externalRecipeIds);
    void updateMealPlan(Long userId, Long mealPlanId, String newName);
}
