package net.barnowlstudio.food_waste_backend.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "detailed_recipe")
public class DetailedRecipeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "external_recipe_id", nullable = false, unique = true)
    private Long externalRecipeId;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "ready_in_minutes")
    private Long readyInMinutes;

    @Column(name = "servings")
    private Long servings;

    @Column(name = "summary", columnDefinition = "TEXT")
    private String summary;

    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<InstructionEntity> instructions = new ArrayList<>();

    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RecipeIngredientEntity> ingredients = new ArrayList<>();
}