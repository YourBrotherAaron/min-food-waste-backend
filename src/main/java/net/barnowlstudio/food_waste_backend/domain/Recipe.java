package net.barnowlstudio.food_waste_backend.domain;

import lombok.*;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Recipe {
    private Long id;
    private String title;
    private String imageUrl;
    private Integer readyInMinutes;
    private List<String> ingredients;
    private List<String> instructions;
    private Integer servings;
    private Boolean isFavorite;
}
