package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.business.SpoonacularService;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.domain.Intolerance;
import net.barnowlstudio.food_waste_backend.domain.Recipe;
import net.barnowlstudio.food_waste_backend.domain.Taste;
import net.barnowlstudio.food_waste_backend.dto.external.*;
import net.barnowlstudio.food_waste_backend.mapper.SpoonacularRecipeMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.*;

@Service
public class SpoonacularServiceImpl implements SpoonacularService {

    private static final String BASE_URL = "https://api.spoonacular.com";
    private static final String API_KEY_PARAM = "apiKey";
    // Spoonacular's own tree nut filter lets some recipes through, such as a soup with almond milk
    private static final List<String> TREE_NUTS =
            List.of("almond", "cashew", "hazelnut", "macadamia", "pecan", "pistachio", "walnut");

    private final RestTemplate restTemplate;
    private final SpoonacularRecipeMapper spoonacularRecipeMapper;

    @Value("${spoonacular.api.key}")
    private String apiKey;

    public SpoonacularServiceImpl(
            RestTemplate restTemplate,
            SpoonacularRecipeMapper spoonacularRecipeMapper
    ) {
        this.restTemplate = restTemplate;
        this.spoonacularRecipeMapper = spoonacularRecipeMapper;
    }

    @Override
    public List<Recipe> getRandomRecipes(Taste taste, int number) {
        return searchMainCourses(taste, "random", 0, number);
    }

    @Override
    public List<Recipe> getPopularRecipes(Taste taste, int offset, int number) {
        return searchMainCourses(taste, "popularity", offset, number);
    }

    @Override
    public List<Recipe> getRecipesByName(String name, Taste taste, int number) {
        if (name == null || name.isBlank()) {
            return getPopularRecipes(taste, 0, number);
        }

        Map<String, Object> params = new LinkedHashMap<>();
        params.put("query", name);
        return search(params, taste, number);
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

    private List<Recipe> searchMainCourses(Taste taste, String sort, int offset, int number) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("type", "main course");
        params.put("sort", sort);
        params.put("offset", offset);
        return search(params, taste, number);
    }

    private List<Recipe> search(Map<String, Object> params, Taste taste, int number) {
        params.put(API_KEY_PARAM, apiKey);
        params.put("number", number);
        params.put("addRecipeInformation", true);
        params.put("fillIngredients", true);
        if (!taste.cuisines().isEmpty()) {
            params.put("cuisine", toNames(taste.cuisines()));
        }
        if (taste.diet() != null) {
            params.put("diet", toName(taste.diet()));
        }
        if (!taste.intolerances().isEmpty()) {
            params.put("intolerances", toNames(taste.intolerances()));
        }
        List<String> excluded = new ArrayList<>(taste.dislikedIngredients());
        if (taste.intolerances().contains(Intolerance.TREE_NUT)) {
            excluded.addAll(TREE_NUTS);
        }
        if (!excluded.isEmpty()) {
            params.put("excludeIngredients", String.join(",", excluded));
        }

        // As template variables every value is encoded exactly once, also what the user typed
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(BASE_URL + "/recipes/complexSearch");
        params.keySet().forEach(name -> builder.queryParam(name, "{" + name + "}"));
        URI uri = builder.encode().buildAndExpand(params).toUri();

        try {
            SpoonacularComplexSearchResponse response =
                    restTemplate.getForObject(uri, SpoonacularComplexSearchResponse.class);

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

    // Spoonacular's names are ours in lower case with spaces, such as "middle eastern"
    private String toName(Enum<?> value) {
        return value.name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    private String toNames(List<? extends Enum<?>> values) {
        return values.stream().map(this::toName).collect(Collectors.joining(","));
    }
}
