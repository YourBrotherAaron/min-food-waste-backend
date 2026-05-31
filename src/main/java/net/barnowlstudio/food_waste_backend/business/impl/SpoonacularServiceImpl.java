package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.business.SpoonacularService;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.domain.Recipe;
import net.barnowlstudio.food_waste_backend.dto.external.*;
import net.barnowlstudio.food_waste_backend.mapper.SpoonacularRecipeMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.*;

@Service
public class SpoonacularServiceImpl implements SpoonacularService {

    private static final String BASE_URL = "https://api.spoonacular.com";
    private static final String API_KEY_PARAM = "apiKey";

    private final RestTemplate restTemplate;
    private final SpoonacularRecipeMapper spoonacularRecipeMapper;

    @Value("${spoonacular.api.key}")
    private String apiKey;

    @Value("${spoonacular.recipes.pageSize:30}")
    private int pageSize;

    public SpoonacularServiceImpl(
            RestTemplate restTemplate,
            SpoonacularRecipeMapper spoonacularRecipeMapper
    ) {
        this.restTemplate = restTemplate;
        this.spoonacularRecipeMapper = spoonacularRecipeMapper;
    }

    @Override
    public List<Recipe> getRecipes() {
        return searchRecipes(null);
    }

    @Override
    public List<Recipe> getRecipesByName(String name) {
        return searchRecipes(name);
    }

    @Override
    public Recipe getRecipeById(long recipeId) {
        String url = UriComponentsBuilder
                .fromUriString(BASE_URL + "/recipes/{id}/information")
                .queryParam(API_KEY_PARAM, apiKey)
                .buildAndExpand(recipeId)
                .toUriString();

        try {
            SpoonacularRecipeResponse response =
                    restTemplate.getForObject(url, SpoonacularRecipeResponse.class);

            if (response == null) {
                throw new ResponseStatusException(NOT_FOUND, "Recipe not found");
            }

            return spoonacularRecipeMapper.toRecipe(response);
        } catch (HttpClientErrorException err) {
            if (err.getStatusCode().value() == 402) {
                throw new ResponseStatusException(SERVICE_UNAVAILABLE, "Recipe service daily limit reached");
            }
            throw new ResponseStatusException(BAD_GATEWAY, "Failed to fetch recipes from Spoonacular");
        }
    }

    @Override
    public List<DetailedRecipe> getBulkRecipesByIds(List<Long> recipeIds) {
        if (recipeIds == null || recipeIds.isEmpty()) {
            throw new ResponseStatusException(BAD_REQUEST, "At least one recipe id is required");
        }

        String url = UriComponentsBuilder
                .fromUriString(BASE_URL + "/recipes/informationBulk")
                .queryParam("ids", recipeIds.stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(",")))
                .queryParam(API_KEY_PARAM, apiKey)
                .toUriString();

        try {
            SpoonacularDetailedRecipeResponse[] response =
                    restTemplate.getForObject(url, SpoonacularDetailedRecipeResponse[].class);

            if (response == null || response.length == 0) {
                throw new ResponseStatusException(NOT_FOUND, "Recipe not found");
            }

            return Arrays.stream(response)
                    .map(spoonacularRecipeMapper::toDetailedRecipe)
                    .toList();
        } catch (HttpClientErrorException err) {
            if (err.getStatusCode().value() == 402) {
                throw new ResponseStatusException(SERVICE_UNAVAILABLE, "Recipe service daily limit reached");
            }
            throw new ResponseStatusException(BAD_GATEWAY, "Failed to fetch recipes from Spoonacular");
        }
    }

    private List<Recipe> searchRecipes(String query) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromUriString(BASE_URL + "/recipes/complexSearch")
                .queryParam(API_KEY_PARAM, apiKey)
                .queryParam("number", pageSize)
                .queryParam("sort", "random")
                .queryParam("addRecipeInformation", true);

        if (query == null || query.isBlank()) {
            builder = builder.queryParam("type", "main+course");
        } else {
            builder = builder.queryParam("query", query);
        }

        try {
            SpoonacularComplexSearchResponse response =
                    restTemplate.getForObject(builder.toUriString(), SpoonacularComplexSearchResponse.class);

            if (response == null || response.getResults() == null) {
                throw new ResponseStatusException(BAD_GATEWAY, "Failed to fetch recipes from Spoonacular");
            }

            return response.getResults()
                    .stream()
                    .map(spoonacularRecipeMapper::toRecipe)
                    .toList();
        } catch (HttpClientErrorException err) {
            if (err.getStatusCode().value() == 402) {
                throw new ResponseStatusException(SERVICE_UNAVAILABLE, "Recipe service daily limit reached");
            }
            throw new ResponseStatusException(BAD_GATEWAY, "Failed to fetch recipes from Spoonacular");
        }
    }
}
