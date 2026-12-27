package net.barnowlstudio.food_waste_backend.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Ingredient {
    private Long id;
    private String name;
    private String amount;
    private String unit;

    // The same amount in grams or millilitres. Things such as eggs and spoons stay as they are.
    private String metricAmount;
    private String metricUnit;
}
