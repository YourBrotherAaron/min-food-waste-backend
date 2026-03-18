package net.barnowlstudio.food_waste_backend.dto.external;

import lombok.Data;

@Data
public class SpoonacularMeasuresDto {
    private SpoonacularMeasureUnitDto us;
    private SpoonacularMeasureUnitDto metric;
}
