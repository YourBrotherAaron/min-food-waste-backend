package net.barnowlstudio.food_waste_backend.persistence;

import net.barnowlstudio.food_waste_backend.domain.MealPlan;

import java.util.List;
import java.util.Optional;

public interface MealPlanRepository {
    Optional<List<MealPlan>> getUserMealPlans(String email);
    void addMealPlanToUser(MealPlan mealPlan);
}
