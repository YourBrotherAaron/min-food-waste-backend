package net.barnowlstudio.food_waste_backend.mapper;

import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.domain.Ingredient;
import net.barnowlstudio.food_waste_backend.domain.Instruction;
import net.barnowlstudio.food_waste_backend.domain.Recipe;
import net.barnowlstudio.food_waste_backend.dto.external.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SpoonacularRecipeMapper {

    @Mapping(source = "image", target = "imageUrl")
    @Mapping(source = "aggregateLikes", target = "likes")
    Recipe toRecipe(SpoonacularRecipeResponse dto);

    @Mapping(source = "id", target = "externalId")
    @Mapping(source = "image", target = "imageUrl")
    @Mapping(source = "analyzedInstructions", target = "instructions")
    @Mapping(source = "extendedIngredients", target = "ingredients")
    DetailedRecipe toDetailedRecipe(SpoonacularDetailedRecipeResponse dto);

    @Mapping(target = "id", ignore = true)
    Ingredient toIngredient(SpoonacularExtendedIngredientDto dto);

    default List<Instruction> toInstructions(List<SpoonacularAnalyzedInstructionDto> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            return List.of();
        }
        return dtos.stream()
                .filter(group -> group.getSteps() != null)
                .flatMap(group -> group.getSteps().stream())
                .map(this::toInstruction)
                .toList();

    }

    @Mapping(source = "number", target = "stepNumber")
    @Mapping(target = "id", ignore = true)
    Instruction toInstruction(SpoonacularInstructionStepDto dto);
}