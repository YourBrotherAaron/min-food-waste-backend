package net.barnowlstudio.food_waste_backend.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateMealPlanRequest {

    @NotNull(message = "Meal plan id is required")
    @Min(value = 1, message = "Meal plan id must be greater than 0")
    private Long mealPlanId;

    @NotBlank(message = "Meal plan name is required")
    @Size(min = 2, max = 100, message = "Meal plan name must be between 2 and 100 characters")
    private String name;
}