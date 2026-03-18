package net.barnowlstudio.food_waste_backend.dto.external;

import lombok.Data;

@Data
public class SpoonacularExtendedIngredientDto {
    private String name;
    private String amount;
    private String unit;
    private SpoonacularMeasuresDto measures;
}
