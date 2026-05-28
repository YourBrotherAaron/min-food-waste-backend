package net.barnowlstudio.food_waste_backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DetailedRecipeDTO {

    private Long id;

    @NotNull(message = "External recipe id is required")
    @Min(value = 1, message = "External recipe id must be greater than 0")
    private Long externalId;

    @Size(max = 1000, message = "Image URL cannot exceed 1000 characters")
    private String imageUrl;

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title cannot exceed 255 characters")
    private String title;

    @NotNull(message = "Ready in minutes is required")
    @Min(value = 1, message = "Ready in minutes must be greater than 0")
    private Long readyInMinutes;

    @NotNull(message = "Servings is required")
    @Min(value = 1, message = "Servings must be greater than 0")
    private Long servings;

    @Size(max = 5000, message = "Summary cannot exceed 5000 characters")
    private String summary;

    @Valid
    @NotNull(message = "Instructions are required")
    private List<InstructionDTO> instructions;

    @Valid
    @NotNull(message = "Ingredients are required")
    private List<IngredientDTO> ingredients;
}
