package net.barnowlstudio.food_waste_backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.MealPlanService;
import net.barnowlstudio.food_waste_backend.domain.*;
import net.barnowlstudio.food_waste_backend.dto.MealPlanDTO;
import net.barnowlstudio.food_waste_backend.dto.request.AddMealPlanToUserRequest;
import net.barnowlstudio.food_waste_backend.dto.request.UpdateMealPlanRequest;
import net.barnowlstudio.food_waste_backend.mapper.MealPlanMapper;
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
    private final MealPlanMapper mealPlanMapper;

    @GetMapping("/me")
    public ResponseEntity<List<MealPlanDTO>> getUserMealPlans(
            @AuthenticationPrincipal UserPrincipal principal)
    {
        List<MealPlan> retrievedMealPlans =
                mealPlanService.getUserMealPlans(principal.getUsername());

        List<MealPlanDTO> response = retrievedMealPlans
                .stream()
                .map(mealPlanMapper::toDTO)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{mealPlanId}")
    public ResponseEntity<MealPlanDTO> getMealPlanById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long mealPlanId
    ) {
        MealPlan retrieved = mealPlanService.getUserMealPlanById(
            principal.getUsername(),
            mealPlanId
        );

        return ResponseEntity.ok(mealPlanMapper.toDTO(retrieved));
    }

    @PostMapping()
    public ResponseEntity<MealPlanDTO> addMealPlanToUser(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AddMealPlanToUserRequest request
    ) {
        MealPlan saved = mealPlanService.addMealPlanToUser(
                principal.getUsername(),
                request.getName(),
                request.getExternalRecipeIds()
        );

        return ResponseEntity.ok(mealPlanMapper.toDTO(saved));
    }

    @PatchMapping("/me")
    public ResponseEntity<Void> updateUserMealPlan(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdateMealPlanRequest request
    ) {
        mealPlanService.updateMealPlan(principal.getUsername(), request.getMealPlanId(), request.getName());
        return ResponseEntity.noContent().build();
    }
}
