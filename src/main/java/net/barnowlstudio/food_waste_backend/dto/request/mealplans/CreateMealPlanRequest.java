package net.barnowlstudio.food_waste_backend.dto.request.mealplans;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateMealPlanRequest {
    @NotBlank(message = "Meal plan name is required")
    private String name;

    @NotEmpty(message = "Meals cannot be empty")
    @Valid
    private List<CreateMealRequest> meals;
}
