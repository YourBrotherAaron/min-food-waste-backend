package net.barnowlstudio.food_waste_backend.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DetailedRecipe {
    private Long id;
    private Long externalId;
    private String imageUrl;
    private String title;
    private Long readyInMinutes;
    private Long servings;
    private String summary;
    private List<Instruction> instructions;
    private List<Ingredient> ingredients;
}
