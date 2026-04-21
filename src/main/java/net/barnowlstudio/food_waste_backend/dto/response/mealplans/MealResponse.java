package net.barnowlstudio.food_waste_backend.dto.response.mealplans;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MealResponse {
    private Long id;
    private Long recipeId;
    private String recipeName;
    private String imageUrl;
}
