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
    @Mapping(source = "missedIngredients", target = "ingredients")
    Recipe toRecipe(SpoonacularRecipeResponse dto);

    @Mapping(source = "id", target = "externalId")
    @Mapping(source = "image", target = "imageUrl")
    @Mapping(source = "analyzedInstructions", target = "instructions")
    @Mapping(source = "extendedIngredients", target = "ingredients")
    DetailedRecipe toDetailedRecipe(SpoonacularDetailedRecipeResponse dto);

    default List<String> toIngredientNames(List<SpoonacularExtendedIngredientDto> dtos) {
        if (dtos == null) {
            return List.of();
        }
        return dtos.stream()
                .map(SpoonacularExtendedIngredientDto::getName)
                .filter(name -> name != null && !name.isBlank())
                .distinct()
                .toList();
    }

    // Spoonacular's own amount can be in any unit, but it also sends it in US and in metric units
    default Ingredient toIngredient(SpoonacularExtendedIngredientDto dto) {
        SpoonacularMeasuresDto measures = dto.getMeasures();
        SpoonacularMeasureUnitDto us = measures == null ? null : measures.getUs();
        SpoonacularMeasureUnitDto metric = measures == null ? null : measures.getMetric();

        return Ingredient.builder()
                .name(dto.getName())
                .amount(us == null ? dto.getAmount() : String.valueOf(us.getAmount()))
                .unit(us == null ? dto.getUnit() : us.getUnitShort())
                .metricAmount(metric == null ? dto.getAmount() : String.valueOf(metric.getAmount()))
                .metricUnit(metric == null ? dto.getUnit() : metric.getUnitShort())
                .build();
    }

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