package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.domain.MealPlan;

import java.time.LocalDateTime;
import java.util.List;

public interface MealPlanService {
    List<MealPlan> getUserMealPlans(String email);
    MealPlan getUserMealPlanById(String email, Long mealPlanId);
    MealPlan addMealPlanToUser(String email, String mealPlanName, List<Long> externalRecipeIds);
    void updateMealPlan(String email, Long mealPlanId, String newName);
}
