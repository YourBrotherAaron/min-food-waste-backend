package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.business.MealPlanService;
import net.barnowlstudio.food_waste_backend.business.SpoonacularService;
import net.barnowlstudio.food_waste_backend.domain.MealPlan;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.persistence.MealPlanRepository;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MealPlanServiceImpl implements MealPlanService {
    private final SpoonacularService spoonacularService;
    private final MealPlanRepository mealPlanRepository;
    private final UserRepository userRepository;

    @Override
    public List<MealPlan> getUserMealPlans(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be blank");
        }

        User existing = userRepository.findByEmail(email)
                .orElseThrow(() -> UserNotFoundException.byEmail(email));

        return mealPlanRepository.getUserMealPlans(existing.getEmail());
    }

    @Override
    public MealPlan getUserMealPlanById(String email, Long mealPlanId) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be blank");
        }

        if (mealPlanId == null || mealPlanId < 1) {
            throw new IllegalArgumentException("Meal plan id must be greater than 0");
        }

        MealPlan retrieved = mealPlanRepository.findByIdAndUserEmail(mealPlanId, email);

        return mealPlanRepository.save(
                email,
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
    public MealPlan addMealPlanToUser(String email, String mealPlanName, List<Long> externalRecipeIds) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be blank");
        }
        if (mealPlanName == null || mealPlanName.isBlank()) {
            throw new IllegalArgumentException("Meal plan name cannot be blank");
        }
        if (externalRecipeIds == null || externalRecipeIds.isEmpty()) {
            throw new IllegalArgumentException("External recipe ids cannot be empty");
        }

        User existing = userRepository.findByEmail(email)
                .orElseThrow(() -> UserNotFoundException.byEmail(email));

        MealPlan toSave = MealPlan.builder()
                .name(mealPlanName)
                .createdAt(LocalDateTime.now())
                .lastOpened(LocalDateTime.now())
                .meals(spoonacularService.getBulkRecipesByIds(externalRecipeIds))
                .build();

        return mealPlanRepository.addMealPlanToUser(existing.getEmail(), toSave);
    }

    @Override
    public void updateMealPlan(String email, Long mealPlanId, String newName) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be blank");
        }

        if (mealPlanId == null || mealPlanId < 1) {
            throw new IllegalArgumentException("Meal plan id must be greater than 0");
        }

        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("New name cannot be blank");
        }

        MealPlan toUpdate = mealPlanRepository.findByIdAndUserEmail(mealPlanId, email);

        if (!newName.equals(toUpdate.getName())) {
            MealPlan toSave = MealPlan.builder()
                    .id(toUpdate.getId())
                    .name(newName)
                    .lastOpened(toUpdate.getLastOpened())
                    .createdAt(toUpdate.getCreatedAt())
                    .meals(toUpdate.getMeals())
                    .build();

            mealPlanRepository.save(email, toSave);
        }
    }
}
