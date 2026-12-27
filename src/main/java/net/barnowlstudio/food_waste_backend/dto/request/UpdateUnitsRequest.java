package net.barnowlstudio.food_waste_backend.dto.request;

import jakarta.validation.constraints.NotNull;
import net.barnowlstudio.food_waste_backend.domain.Units;

public record UpdateUnitsRequest(@NotNull(message = "Units are required") Units units) {
}
