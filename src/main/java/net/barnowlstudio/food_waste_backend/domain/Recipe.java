package net.barnowlstudio.food_waste_backend.domain;

import lombok.*;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Recipe {
    private Long id;
    private String title;
    private String imageUrl;
    private Integer readyInMinutes;
    private Integer servings;
    private Boolean isFavorite;
}
