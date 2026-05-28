package net.barnowlstudio.food_waste_backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstructionDTO {

    private Long id;

    @NotNull(message = "Step number is required")
    @Min(value = 1, message = "Step number must be greater than 0")
    private Long stepNumber;

    @NotBlank(message = "Step is required")
    @Size(max = 5000, message = "Step cannot exceed 5000 characters")
    private String step;
}