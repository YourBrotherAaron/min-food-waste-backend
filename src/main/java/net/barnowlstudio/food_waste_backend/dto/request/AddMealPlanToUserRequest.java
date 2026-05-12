package net.barnowlstudio.food_waste_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AddMealPlanToUserRequest {

    @NotBlank(message = "Meal plan name is required")
    @Size(max = 255, message = "Meal plan name cannot exceed 255 characters")
    private String name;

    @NotEmpty(message = "At least one recipe is required")
    private List<
            @NotNull(message = "Recipe id cannot be null")
            @Positive(message = "Recipe id must be greater than 0")
                    Long
            > externalRecipeIds;
}