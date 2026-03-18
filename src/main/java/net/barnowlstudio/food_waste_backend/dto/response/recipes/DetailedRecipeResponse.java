package net.barnowlstudio.food_waste_backend.dto.response.recipes;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DetailedRecipeResponse {
    private Long id;
    private String imageUrl;
    private String title;
    private Long readyInMinutes;
    private Long servings;
    private String summary;
    private List<InstructionStepResponse> instructions;
    private List<IngredientResponse> ingredients;
}
