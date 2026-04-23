package net.barnowlstudio.food_waste_backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.MealPlanService;
import net.barnowlstudio.food_waste_backend.domain.MealPlan;
import net.barnowlstudio.food_waste_backend.domain.Meal;
import net.barnowlstudio.food_waste_backend.domain.UserPrincipal;
import net.barnowlstudio.food_waste_backend.dto.request.mealplans.CreateMealPlanRequest;
import net.barnowlstudio.food_waste_backend.dto.response.mealplans.MealPlanResponse;
import net.barnowlstudio.food_waste_backend.dto.response.mealplans.MealResponse;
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
    public ResponseEntity<List<MealPlanResponse>> getUserMealPlans(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<MealPlan> retrievedMealPlans =
                mealPlanService.getUserMealPlans(principal.getUsername());

        List<MealPlanResponse> response = retrievedMealPlans.stream()
                .map(this::mapMealPlanToResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    @PostMapping()
    public ResponseEntity<MealPlanResponse> addMealPlanToUser(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateMealPlanRequest request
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

        MealPlan saved = mealPlanService.addMealPlanToUser(principal.getUsername(), toCreate);

        return ResponseEntity.ok(mapMealPlanToResponse(saved));
    }

    private MealPlanResponse mapMealPlanToResponse(MealPlan mealPlan){
        return MealPlanResponse.builder()
                .id(mealPlan.getId())
                .name(mealPlan.getName())
                .createdAt(mealPlan.getCreatedAt())
                .meals(mealPlan.getMeals().stream()
                        .map(this::mapMealToResponse)
                        .toList())
                .build();
    }

    private MealResponse mapMealToResponse(Meal meal) {
        return MealResponse.builder()
                .id(meal.getId())
                .recipeId(meal.getRecipeId())
                .recipeName(meal.getRecipeName())
                .imageUrl(meal.getImageUrl())
                .build();
    }
}
