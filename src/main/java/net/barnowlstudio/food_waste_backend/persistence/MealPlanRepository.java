package net.barnowlstudio.food_waste_backend.persistence;

import net.barnowlstudio.food_waste_backend.domain.MealPlan;

import java.util.List;

public interface MealPlanRepository {
    MealPlan save(Long userId, MealPlan mealPlan);
    List<MealPlan> getUserMealPlans(Long userId);
    MealPlan findByIdAndUserId(Long id, Long userId);
    MealPlan addMealPlanToUser(Long userId, MealPlan mealPlan);

}
