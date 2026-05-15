package net.barnowlstudio.food_waste_backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MealPlanDTO {

    private Long id;

    @NotBlank(message = "Meal plan name is required")
    @Size(max = 255, message = "Meal plan name cannot exceed 255 characters")
    private String name;

    private LocalDateTime lastOpened;

    private LocalDateTime createdAt;

    @Valid
    @NotNull(message = "Meals are required")
    private List<DetailedRecipeDTO> meals;
}