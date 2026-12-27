package net.barnowlstudio.food_waste_backend.business.impl;

import jakarta.persistence.EntityManager;
import net.barnowlstudio.food_waste_backend.AbstractIntegrationTest;
import net.barnowlstudio.food_waste_backend.business.SpoonacularService;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.domain.Ingredient;
import net.barnowlstudio.food_waste_backend.persistence.RecipeRepository;
import net.barnowlstudio.food_waste_backend.persistence.util.RecipeEntityResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

class MetricAmountsBackfillTest extends AbstractIntegrationTest {
    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private RecipeEntityResolver resolver;

    @Autowired
    private EntityManager entityManager;

    private final SpoonacularService spoonacularService = mock(SpoonacularService.class);
    // Not the bean, which runs in another thread and would not see this test's transaction
    private MetricAmountsBackfill backfill;

    @BeforeEach
    void setUp() {
        backfill = new MetricAmountsBackfill(recipeRepository, spoonacularService);
        save(recipe(1L, Ingredient.builder().name("sugar").amount("0.25").unit("cup").build()));
        save(recipe(2L, Ingredient.builder().name("beef").amount("1").unit("lb").build()));
        save(recipe(3L, Ingredient.builder().name("egg").amount("2").unit("").metricAmount("2").metricUnit("").build()));
    }

    private DetailedRecipe recipe(Long id, Ingredient... ingredients) {
        return DetailedRecipe.builder().externalId(id).title("Recipe " + id)
                .instructions(List.of()).ingredients(List.of(ingredients)).build();
    }

    private void save(DetailedRecipe recipe) {
        resolver.findOrCreate(recipe);
        reload();
    }

    // So the next step really reads from the database
    private void reload() {
        entityManager.flush();
        entityManager.clear();
    }

    private List<String> metricAmounts(Long id) {
        reload();
        return recipeRepository.findByExternalRecipeId(id).getIngredients().stream()
                .map(ingredient -> ingredient.getMetricAmount() + " " + ingredient.getMetricUnit()).sorted().toList();
    }

    @Test
    void fillIn_ShouldReplaceTheIngredients_AndAskOnlyOnce() {
        when(spoonacularService.getBulkRecipesByIds(anyList())).thenReturn(List.of(recipe(1L,
                Ingredient.builder().name("sugar").amount("0.25").unit("cups").metricAmount("50.0").metricUnit("g").build(),
                Ingredient.builder().name("sugar").amount("2.0").unit("Tbsps").metricAmount("2.0").metricUnit("Tbsps").build())));

        backfill.fillIn();

        assertEquals(List.of("2.0 Tbsps", "50.0 g"), metricAmounts(1L));
        // Spoonacular did not return this one
        assertEquals(List.of("1 lb"), metricAmounts(2L));

        backfill.fillIn();
        verify(spoonacularService, times(1)).getBulkRecipesByIds(any());
    }

    @Test
    void fillIn_ShouldChangeNothing_WhenSpoonacularIsNotAvailable() {
        when(spoonacularService.getBulkRecipesByIds(anyList()))
                .thenThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Recipe service daily limit reached"));

        backfill.fillIn();

        reload();
        assertEquals(List.of(1L, 2L), recipeRepository.findIdsWithoutMetricAmounts().stream().sorted().toList());
        assertEquals("0.25", recipeRepository.findByExternalRecipeId(1L).getIngredients().getFirst().getAmount());
    }
}
