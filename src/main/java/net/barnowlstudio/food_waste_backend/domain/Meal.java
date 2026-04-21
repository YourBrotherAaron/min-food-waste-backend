package net.barnowlstudio.food_waste_backend.domain;

import lombok.*;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode
public class Meal {
    private Long id;
    private Long recipeId;
    private String recipeName;
    private String imageUrl;
}
