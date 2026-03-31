package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.business.SpoonacularService;
import net.barnowlstudio.food_waste_backend.business.converters.DetailedRecipeConverter;
import net.barnowlstudio.food_waste_backend.business.converters.RecipeConverter;
import net.barnowlstudio.food_waste_backend.dto.external.SpoonacularComplexSearchResponse;
import net.barnowlstudio.food_waste_backend.dto.external.SpoonacularDetailedRecipeResponse;
import net.barnowlstudio.food_waste_backend.dto.external.SpoonacularRecipeResponse;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.DetailedRecipeResponse;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.PagedRecipesResponse;
import org.springframework.beans.factory.annotation.Value;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.RecipeResponse;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.*;

@Service
@Profile("real")
public class SpoonacularServiceImpl implements SpoonacularService {
    private final RestTemplate restTemplate;

    @Value("${spoonacular.api.key}")
    private String apiKey;

    @Value("${spoonacular.recipes.pageSize:30}")
    private int pageSize;

    public SpoonacularServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // TODO : Random can create duplicates, find a batter way to minimise duplicates
    @Override
    public PagedRecipesResponse getRecipes(int offset){
        String url = String.format(
                "https://api.spoonacular.com/recipes/complexSearch?apiKey=%s&number=%d&offset=%d&sort=random&addRecipeInformation=true&type=main course",
                apiKey,
                pageSize,
                offset
        );

        SpoonacularComplexSearchResponse spoonacularResponse =
                restTemplate.getForObject(url, SpoonacularComplexSearchResponse.class);

        // TODO: Custom responde for unable to access SpoonAcular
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

    @Override
    public List<DetailedRecipeResponse> getBulkRecipesByIds(List<Long> recipeIds) {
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
                .map(DetailedRecipeConverter::toResponse)
                .toList();
    }
}
