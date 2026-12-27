package net.barnowlstudio.food_waste_backend.dto.response.recipes;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
}
