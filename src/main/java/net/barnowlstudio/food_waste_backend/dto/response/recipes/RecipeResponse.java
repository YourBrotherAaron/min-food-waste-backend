package net.barnowlstudio.food_waste_backend.dto.response.recipes;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecipeResponse {
    private Long id;
    private String title;
    private String imageUrl;
    private Long readyInMinutes;
    private Long servings;
    private String summary;
    private Float healthScore;
    private String sourceName;
    private String sourceUrl;
    private List<String> diets;
    private List<String> ingredients;
}
