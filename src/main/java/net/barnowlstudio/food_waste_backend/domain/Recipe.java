package net.barnowlstudio.food_waste_backend.domain;

import lombok.*;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
public class Recipe {
    private Long id;
    private String title;
    private String imageUrl;
    private Long readyInMinutes;
    private Long servings;
    private String summary;
    private Float healthScore;
    private String sourceName;
    private String sourceUrl;
    private Integer likes;
    private List<String> diets;
    private List<String> ingredients;
}
