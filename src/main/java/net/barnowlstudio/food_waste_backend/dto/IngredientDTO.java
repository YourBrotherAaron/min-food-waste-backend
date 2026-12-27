package net.barnowlstudio.food_waste_backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IngredientDTO {

    private Long id;

    @NotBlank(message = "Ingredient name is required")
    @Size(max = 255, message = "Ingredient name cannot exceed 255 characters")
    private String name;

    @NotNull(message = "Ingredient amount is required")
    @Min(value = 0, message = "Ingredient amount cannot be negative")
    private String amount;

    @Size(max = 255, message = "Ingredient unit cannot exceed 255 characters")
    private String unit;

    // The same amount in grams or millilitres. Things such as eggs and spoons stay as they are.
    @Size(max = 255, message = "Metric amount cannot exceed 255 characters")
    private String metricAmount;

    @Size(max = 255, message = "Metric unit cannot exceed 255 characters")
    private String metricUnit;
}