package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.domain.MealPlan;
import net.barnowlstudio.food_waste_backend.dto.response.mealplans.MealPlanResponse;

import java.util.List;

public interface MealPlanService {
    List<MealPlan> getUserMealPlans(String email);
    MealPlan addMealPlanToUser(String email, MealPlan mealPlan);
}
