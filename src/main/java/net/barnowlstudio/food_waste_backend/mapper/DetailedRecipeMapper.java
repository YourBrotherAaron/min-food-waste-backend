package net.barnowlstudio.food_waste_backend.mapper;

import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.dto.DetailedRecipeDTO;
import org.mapstruct.Mapper;

@Mapper(
        componentModel = "spring",
        uses = {
                IngredientMapper.class,
                InstructionMapper.class
        }
)
public interface DetailedRecipeMapper {

    DetailedRecipeDTO toDTO(DetailedRecipe domain);

    DetailedRecipe toDomain(DetailedRecipeDTO dto);
}
