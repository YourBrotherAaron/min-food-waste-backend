package net.barnowlstudio.food_waste_backend.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Instruction {
    private Long id;
    private Long stepNumber;
    private String step;
}
