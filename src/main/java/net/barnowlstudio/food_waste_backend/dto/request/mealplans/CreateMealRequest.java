package net.barnowlstudio.food_waste_backend.dto.request.mealplans;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateMealRequest {
    @NotNull(message = "External recipe id is required")
    private Long recipeId;

    @NotBlank(message = "Recipe name is required")
    private String recipeName;

    @NotBlank(message = "Image url is required")
    private String imageUrl;
}
