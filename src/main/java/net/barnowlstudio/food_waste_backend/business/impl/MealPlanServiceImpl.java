package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.MealPlanService;
import net.barnowlstudio.food_waste_backend.domain.MealPlan;
import net.barnowlstudio.food_waste_backend.dto.response.mealplans.MealPlanResponse;
import net.barnowlstudio.food_waste_backend.persistence.MealPlanRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class MealPlanServiceImpl implements MealPlanService {
    private final MealPlanRepository mealPlanRepository;

    @Override
    public List<MealPlan> getUserMealPlans(String email) {
        return mealPlanRepository.getUserMealPlans(email);
    }

    @Override
    public MealPlan addMealPlanToUser(String email, MealPlan request) {
        int weekNumber = LocalDate.now().get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear());

        MealPlan toSave = MealPlan.builder()
                .name("Meal plan of week #" + weekNumber)
                .createdAt(LocalDateTime.now())
                .meals(request.getMeals())
                .build();

        return mealPlanRepository.addMealPlanToUser(email, toSave);
    }
}
