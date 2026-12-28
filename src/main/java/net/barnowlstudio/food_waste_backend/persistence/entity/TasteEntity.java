package net.barnowlstudio.food_waste_backend.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import net.barnowlstudio.food_waste_backend.domain.Cuisine;
import net.barnowlstudio.food_waste_backend.domain.Diet;
import net.barnowlstudio.food_waste_backend.domain.Intolerance;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "user_tastes")
public class TasteEntity {
    @Id
    private Long userId;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private List<Cuisine> cuisines;

    @Enumerated(EnumType.STRING)
    private Diet diet;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private List<Intolerance> intolerances;

    @Column(nullable = false)
    private List<String> dislikedIngredients;

    private Instant allergyConsentAt;
}
