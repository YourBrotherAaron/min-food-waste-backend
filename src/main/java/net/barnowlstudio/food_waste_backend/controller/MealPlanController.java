package net.barnowlstudio.food_waste_backend.controller;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.MealPlanService;
import net.barnowlstudio.food_waste_backend.domain.MealPlan;
import net.barnowlstudio.food_waste_backend.domain.Meal;
import net.barnowlstudio.food_waste_backend.domain.UserPrincipal;
import net.barnowlstudio.food_waste_backend.dto.request.mealplans.CreateMealPlanRequest;
import net.barnowlstudio.food_waste_backend.dto.response.mealplans.MealPlanResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/meal-plan")
@RequiredArgsConstructor
public class MealPlanController {
    private final MealPlanService mealPlanService;

    @GetMapping("/me")
    public ResponseEntity<List<MealPlanResponse>> getUserMealPplans(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<MealPlanResponse> response = mealPlanService.getUserMealPlans(principal.getUsername());
        return ResponseEntity.ok(response);
    }

    @PutMapping()
    public ResponseEntity<Void> addMealPlanToUser(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody CreateMealPlanRequest request
    ) {
        MealPlan toCreate = MealPlan.builder()
            .name(request.getName())
            .meals(
                request.getMeals().stream()
                    .map(meal -> Meal.builder()
                        .recipeId(meal.getRecipeId())
                        .recipeName(meal.getRecipeName())
                        .imageUrl(meal.getImageUrl())
                        .build())
                    .toList()
            )
            .build();

        mealPlanService.addMealPlanToUser(principal.getUsername(), toCreate);

        return ResponseEntity.noContent().build();
    }

}
