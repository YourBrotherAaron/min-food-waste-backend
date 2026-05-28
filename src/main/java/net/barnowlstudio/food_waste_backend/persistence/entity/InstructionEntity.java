package net.barnowlstudio.food_waste_backend.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "instruction")
public class InstructionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipe_id", nullable = false)
    private DetailedRecipeEntity recipe;

    @Column(name = "step_number", nullable = false)
    private Long stepNumber;

    @Column(name = "step", nullable = false, columnDefinition = "TEXT")
    private String step;
}