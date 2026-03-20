package net.barnowlstudio.food_waste_backend.business.impl;

import jakarta.annotation.PostConstruct;
import net.barnowlstudio.food_waste_backend.business.ISpoonacularService;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.DetailedRecipeResponse;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.PagedRecipesResponse;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.RecipeResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;  // ✅ 3.x
import tools.jackson.databind.ObjectMapper;     // ✅ 3.x

import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Profile("fake")
public class FakeSpoonAcularService implements ISpoonacularService {

    @Value("${spoonacular.recipes.pageSize:10}")
    private int PAGE_SIZE;

    private final ObjectMapper objectMapper;

    public FakeSpoonAcularService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    private List<RecipeResponse> fakeRecipes = Collections.emptyList();
    private List<DetailedRecipeResponse> fakeDetailedRecipes = Collections.emptyList();
    private Map<Long, RecipeResponse> fakeRecipesById = Collections.emptyMap();
    private Map<Long, DetailedRecipeResponse> fakeDetailedRecipesById = Collections.emptyMap();

    @PostConstruct
    public void init() {
        try (
                InputStream recipesStream = new ClassPathResource("fake-data/fake-recipes.json").getInputStream();
                InputStream detailedStream = new ClassPathResource("fake-data/fake-detailed-recipes.json").getInputStream()
        ) {
            fakeRecipes = objectMapper.readValue(
                    recipesStream,
                    new TypeReference<List<RecipeResponse>>() {}
            );

            fakeDetailedRecipes = objectMapper.readValue(
                    detailedStream,
                    new TypeReference<List<DetailedRecipeResponse>>() {}
            );

            fakeRecipesById = fakeRecipes.stream()
                    .collect(Collectors.toMap(RecipeResponse::getId, Function.identity()));

            fakeDetailedRecipesById = fakeDetailedRecipes.stream()
                    .collect(Collectors.toMap(DetailedRecipeResponse::getId, Function.identity()));

        } catch (Exception e) {
            throw new IllegalStateException("Failed to load fake recipe data", e);
        }
    }

    @Override
    public PagedRecipesResponse getRecipes(int offset) {
        int totalResults = fakeRecipes.size();
        List<RecipeResponse> page = fakeRecipes.stream()
                .skip(offset)
                .limit(PAGE_SIZE)
                .toList();

        int nextOffset = offset + PAGE_SIZE;
        boolean hasMore = nextOffset < totalResults;

        return PagedRecipesResponse.builder()
                .recipes(page)
                .offset(offset)
                .pageSize(PAGE_SIZE)
                .totalResults(totalResults)
                .nextOffset(nextOffset)
                .hasMore(hasMore)
                .build();
    }

    @Override
    public RecipeResponse getRecipeById(long recipeId) {
        return fakeRecipesById.get(recipeId);
    }

    @Override
    public List<DetailedRecipeResponse> getBulkRecipesByIds(List<Long> recipeIds) {
        return recipeIds.stream()
                .map(fakeDetailedRecipesById::get)
                .filter(r -> r != null)
                .toList();
    }
}