package net.barnowlstudio.food_waste_backend.dto.external;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SpoonacularRecipeResponse {
    private Long id;
    private String title;
    private String image;
    private Long readyInMinutes;
    private Long servings;
    private String summary;
    private Float healthScore;
    private String sourceName;
    private String sourceUrl;
    private Integer aggregateLikes;
    private List<String> diets;
    // "Missed" because the search doesn't name any ingredients, so this is all of them
    private List<SpoonacularExtendedIngredientDto> missedIngredients;
}
