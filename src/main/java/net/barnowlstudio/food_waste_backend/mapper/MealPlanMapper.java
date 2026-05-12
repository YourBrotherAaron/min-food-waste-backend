package net.barnowlstudio.food_waste_backend.mapper;

import net.barnowlstudio.food_waste_backend.domain.MealPlan;
import net.barnowlstudio.food_waste_backend.dto.MealPlanDTO;
import org.mapstruct.Mapper;

@Mapper(
        componentModel = "spring",
        uses = {
                DetailedRecipeMapper.class
        }
)
public interface MealPlanMapper {

        MealPlanDTO toDTO(MealPlan domain);

        MealPlan toDomain(MealPlanDTO dto);
}
