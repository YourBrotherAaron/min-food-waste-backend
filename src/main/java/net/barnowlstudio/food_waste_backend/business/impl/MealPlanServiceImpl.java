package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.MealPlanService;
import net.barnowlstudio.food_waste_backend.domain.MealPlan;
import net.barnowlstudio.food_waste_backend.dto.response.mealplans.MealPlanResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MealPlanServiceImpl implements MealPlanService {

    @Override
    public List<MealPlanResponse> getUserMealPlans(String email) {
        return null;
    }

    @Override
    public void addMealPlanToUser(String email, MealPlan mealPlan) {

    }
}
