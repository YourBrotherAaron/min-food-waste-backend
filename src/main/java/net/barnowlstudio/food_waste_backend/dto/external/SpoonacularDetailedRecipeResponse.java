package net.barnowlstudio.food_waste_backend.dto.external;

import lombok.Data;

import java.util.List;

@Data
public class SpoonacularDetailedRecipeResponse {
    private Long id;
    private String image;
    private String title;
    private Long readyInMinutes;
    private Long servings;
    private String summary;
    private List<SpoonacularExtendedIngredientDto> extendedIngredients;
    private List<SpoonacularAnalyzedInstructionDto> analyzedInstructions;
}
