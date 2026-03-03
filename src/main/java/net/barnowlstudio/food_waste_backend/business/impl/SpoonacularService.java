package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.business.converters.RecipeConverter;
import net.barnowlstudio.food_waste_backend.dto.external.SpoonacularComplexSearchResponse;
import net.barnowlstudio.food_waste_backend.dto.external.SpoonacularRecipeResponse;
import net.barnowlstudio.food_waste_backend.dto.response.PagedRecipesResponse;
import org.springframework.beans.factory.annotation.Value;
import net.barnowlstudio.food_waste_backend.business.ISpoonacularService;
import net.barnowlstudio.food_waste_backend.dto.external.SpoonacularRandomRecipesResponse;
import net.barnowlstudio.food_waste_backend.dto.response.RandomRecipesResponse;
import net.barnowlstudio.food_waste_backend.dto.response.RecipeResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.BAD_GATEWAY;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class SpoonacularService implements ISpoonacularService {
    private final RestTemplate restTemplate;

    @Value("${spoonacular.api.key}")
    private String apiKey;

    @Value("${spoonacular.recipes.pageSize:30}")
    private int pageSize;

    public SpoonacularService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // TODO : Random can create duplicates, find a batter way to minimise duplicates
    @Override
    public PagedRecipesResponse getRecipes(int offset){
        String url = String.format(
                "https://api.spoonacular.com/recipes/complexSearch?apiKey=%s&number=%d&offset=%d&sort=random&addRecipeInformation=true&fillIngredients=true",
                apiKey,
                pageSize,
                offset
        );

        SpoonacularComplexSearchResponse spoonacularResponse =
                restTemplate.getForObject(url, SpoonacularComplexSearchResponse.class);

        if (spoonacularResponse == null || spoonacularResponse.getResults() == null) {
            throw new ResponseStatusException(BAD_GATEWAY, "Failed to fetch recipes from Spoonacular");
        }

        List<RecipeResponse> recipes = spoonacularResponse.getResults()
                .stream()
                .map(RecipeConverter::toDomain)
                .map(RecipeConverter::toResponse)
                .toList();

        int totalResults = spoonacularResponse.getTotalResults();
        int nextOffset = offset + pageSize;
        boolean hasMore = nextOffset < totalResults;

        return PagedRecipesResponse.builder()
                .recipes(recipes)
                .offset(offset)
                .pageSize(pageSize)
                .totalResults(totalResults)
                .nextOffset(nextOffset)
                .hasMore(hasMore)
                .build();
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
}
