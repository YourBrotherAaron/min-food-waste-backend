package net.barnowlstudio.food_waste_backend.business.converters;

import net.barnowlstudio.food_waste_backend.dto.external.SpoonacularAnalyzedInstructionDto;
import net.barnowlstudio.food_waste_backend.dto.external.SpoonacularDetailedRecipeResponse;
import net.barnowlstudio.food_waste_backend.dto.external.SpoonacularExtendedIngredientDto;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.DetailedRecipeResponse;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.IngredientResponse;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.InstructionStepResponse;

import java.util.Collections;
import java.util.List;

public class DetailedRecipeConverter {
    private DetailedRecipeConverter() {}

    public static DetailedRecipeResponse toResponse (SpoonacularDetailedRecipeResponse spoonacularRecipe){
        return DetailedRecipeResponse.builder()
                .id(spoonacularRecipe.getId())
                .imageUrl(spoonacularRecipe.getImage())
                .title(spoonacularRecipe.getTitle())
                .readyInMinutes(spoonacularRecipe.getReadyInMinutes())
                .servings(spoonacularRecipe.getServings())
                .summary(spoonacularRecipe.getSummary())
                .instructions(mapInstructions(spoonacularRecipe.getAnalyzedInstructions()))
                .ingredients(mapIngredients(spoonacularRecipe.getExtendedIngredients()))
                .build();
    }

    private static List<InstructionStepResponse> mapInstructions(
            List<SpoonacularAnalyzedInstructionDto> analyzedInstructions
    ) {
        if (analyzedInstructions == null || analyzedInstructions.isEmpty()) {
            return Collections.emptyList();
        }

        return analyzedInstructions.stream()
                .filter(instructionGroup -> instructionGroup.getSteps() != null)
                .flatMap(instructionGroup -> instructionGroup.getSteps().stream())
                .map(step -> InstructionStepResponse.builder()
                        .stepNumber(step.getNumber())
                        .step(step.getStep())
                        .build())
                .toList();
    }

    private static List<IngredientResponse> mapIngredients(
            List<SpoonacularExtendedIngredientDto> extendedIngredients
    ) {
        if (extendedIngredients == null || extendedIngredients.isEmpty()) {
            return Collections.emptyList();
        }

        return extendedIngredients.stream()
                .map(ingredient -> IngredientResponse.builder()
                        .name(ingredient.getName())
                        .amount(ingredient.getAmount())
                        .unit(ingredient.getUnit())
                        .build())
                .toList();
    }
}
