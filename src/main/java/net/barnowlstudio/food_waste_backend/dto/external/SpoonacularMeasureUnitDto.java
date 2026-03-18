package net.barnowlstudio.food_waste_backend.dto.external;

import lombok.Data;

@Data
public class SpoonacularMeasureUnitDto {
    private double amount;
    private String unitShort;
    private String unitLong;
}
