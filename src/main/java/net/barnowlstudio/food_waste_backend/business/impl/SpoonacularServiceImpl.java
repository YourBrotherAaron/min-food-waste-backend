package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.business.SpoonacularService;
import net.barnowlstudio.food_waste_backend.business.converters.RecipeConverter;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.domain.Ingredient;
import net.barnowlstudio.food_waste_backend.domain.Instruction;
import net.barnowlstudio.food_waste_backend.dto.external.*;
import org.springframework.beans.factory.annotation.Value;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.RecipeResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.*;

@Service
public class SpoonacularServiceImpl implements SpoonacularService {
    private final RestTemplate restTemplate;

    @Value("${spoonacular.api.key}")
    private String apiKey;

    @Value("${spoonacular.recipes.pageSize:30}")
    private int pageSize;

    public SpoonacularServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public List<RecipeResponse> getRecipes(){
        String url = String.format(
                "https://api.spoonacular.com/recipes/complexSearch?apiKey=%s&number=%d&sort=random&addRecipeInformation=true&type=main course",
                apiKey,
                pageSize
        );

        SpoonacularComplexSearchResponse spoonacularResponse =
                restTemplate.getForObject(url, SpoonacularComplexSearchResponse.class);

        if (spoonacularResponse == null || spoonacularResponse.getResults() == null) {
            throw new ResponseStatusException(BAD_GATEWAY, "Failed to fetch recipes from Spoonacular");
        }


        return spoonacularResponse.getResults()
                .stream()
                .map(RecipeConverter::toDomain)
                .map(RecipeConverter::toResponse)
                .toList();
    }

    @Override
    public RecipeResponse getRecipeById(long recipeId){
        String url = String.format(
                "https://api.spoonacular.com/recipes/%d/information?apiKey=%s",
                recipeId,
                apiKey
        );

        SpoonacularRecipeResponse spoonacularResponse = restTemplate.getForObject(url, SpoonacularRecipeResponse.class);

        if (spoonacularResponse == null) {
            throw new ResponseStatusException(NOT_FOUND, "Recipe not found");
        }

        var domain = RecipeConverter.toDomain(spoonacularResponse);
        return RecipeConverter.toResponse(domain);
    }

    @Override
    public List<DetailedRecipe> getBulkRecipesByIds(List<Long> recipeIds) {
        if (recipeIds == null || recipeIds.isEmpty()) {
            throw new ResponseStatusException(BAD_REQUEST, "At least one recipe id is required");
        }

        String idsParam = recipeIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        String url = String.format(
                "https://api.spoonacular.com/recipes/informationBulk?ids=%s&apiKey=%s",
                idsParam,
                apiKey
        );

        SpoonacularDetailedRecipeResponse[] response =
                restTemplate.getForObject(url, SpoonacularDetailedRecipeResponse[].class);

        if (response == null || response.length == 0) {
            throw new ResponseStatusException(NOT_FOUND, "Recipe not found");
        }

        return Arrays.stream(response)
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<RecipeResponse> getRecipesByName(String name) {
        String url = String.format(
                "https://api.spoonacular.com/recipes/complexSearch?apiKey=%s&query=%s&number=%d&addRecipeInformation=true&sort=random",
                apiKey,
                name,
                pageSize
        );

        SpoonacularComplexSearchResponse spoonacularResponse =
                restTemplate.getForObject(url, SpoonacularComplexSearchResponse.class);

        if (spoonacularResponse == null || spoonacularResponse.getResults() == null) {
            throw new ResponseStatusException(BAD_GATEWAY, "Failed to fetch recipes from Spoonacular");
        }

        return spoonacularResponse.getResults()
                .stream()
                .map(RecipeConverter::toDomain)
                .map(RecipeConverter::toResponse)
                .toList();
    }

    private DetailedRecipe toDomain(SpoonacularDetailedRecipeResponse dto) {
        return DetailedRecipe.builder()
                .externalId(dto.getId())
                .imageUrl(dto.getImage())
                .title(dto.getTitle())
                .readyInMinutes(dto.getReadyInMinutes())
                .servings(dto.getServings())
                .summary(dto.getSummary())
                .instructions(mapInstructionsToDomain(dto.getAnalyzedInstructions()))
                .ingredients(mapIngredientsToDomain(dto.getExtendedIngredients()))
                .build();
    }

    private List<Instruction> mapInstructionsToDomain(
            List<SpoonacularAnalyzedInstructionDto> analyzedInstructions
    ) {
        if (analyzedInstructions == null || analyzedInstructions.isEmpty()) {
            return List.of();
        }

        return analyzedInstructions.stream()
                .filter(instructionGroup -> instructionGroup.getSteps() != null)
                .flatMap(instructionGroup -> instructionGroup.getSteps().stream())
                .map(step -> Instruction.builder()
                        .stepNumber(step.getNumber())
                        .step(step.getStep())
                        .build())
                .toList();
    }

    private List<Ingredient> mapIngredientsToDomain(
            List<SpoonacularExtendedIngredientDto> extendedIngredients
    ) {
        if (extendedIngredients == null || extendedIngredients.isEmpty()) {
            return List.of();
        }

        return extendedIngredients.stream()
                .map(ingredient -> Ingredient.builder()
                        .name(ingredient.getName())
                        .amount(ingredient.getAmount())
                        .unit(ingredient.getUnit())
                        .build())
                .toList();
    }
}
