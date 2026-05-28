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
public class SpoonacularComplexSearchResponse {
    private List<SpoonacularRecipeResponse> results;
    private int offset;
    private int number;
    private int totalResults;
}
