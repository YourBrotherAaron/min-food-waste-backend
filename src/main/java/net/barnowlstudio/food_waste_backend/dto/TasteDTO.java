package net.barnowlstudio.food_waste_backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import net.barnowlstudio.food_waste_backend.domain.Cuisine;
import net.barnowlstudio.food_waste_backend.domain.Diet;
import net.barnowlstudio.food_waste_backend.domain.Intolerance;

import java.util.List;

public record TasteDTO(
        @NotNull @Size(max = 30) List<@NotNull Cuisine> cuisines,
        Diet diet,
        @NotNull @Size(max = 30) List<@NotNull Intolerance> intolerances,
        @NotNull @Size(max = 20, message = "At most 20 ingredients")
        List<@NotNull @Pattern(
                regexp = "\\p{L}[\\p{L} '-]{0,39}",
                message = "Use only letters, at most 40 per ingredient") String> dislikedIngredients,
        // Leaving it out means no
        Boolean allergyConsent
) {
    @JsonIgnore
    @AssertTrue(message = "Allergies need your permission")
    public boolean isAllowedToStoreAllergies() {
        return Boolean.TRUE.equals(allergyConsent) || intolerances == null || intolerances.isEmpty();
    }
}
