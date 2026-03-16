package net.barnowlstudio.food_waste_backend.dto.external;

import lombok.Data;

import java.util.List;

@Data
public class SpoonacularRecipeResponse {
    private Long id;
    private String title;
    private String image;
    private Long readyInMinutes;
    private Long servings;
    private String summary;
    private Float healthScore;
}
