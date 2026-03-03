package net.barnowlstudio.food_waste_backend.dto.external;

import lombok.Data;

import java.util.List;

@Data
public class SpoonacularComplexSearchResponse {
    private List<SpoonacularRecipeResponse> results;
    private int offset;
    private int number;
    private int totalResults;
}
