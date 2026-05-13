package net.barnowlstudio.food_waste_backend.persistence;

import net.barnowlstudio.food_waste_backend.domain.MealPlan;

import java.util.List;

public interface MealPlanRepository {
    List<MealPlan> getUserMealPlans(String email);
    MealPlan findByIdAndUserEmail(Long id, String email);
    MealPlan addMealPlanToUser(String email, MealPlan mealPlan);

}
