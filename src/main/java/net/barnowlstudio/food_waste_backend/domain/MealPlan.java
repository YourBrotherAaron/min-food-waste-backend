package net.barnowlstudio.food_waste_backend.domain;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode
public class MealPlan {
    private Long id;
    private String name;
    private LocalDateTime lastOpened;
    private LocalDateTime createdAt;
    private List<DetailedRecipe> meals;
}
