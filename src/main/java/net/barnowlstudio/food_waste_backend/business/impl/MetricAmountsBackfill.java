package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.barnowlstudio.food_waste_backend.business.SpoonacularService;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.persistence.RecipeRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Loads the ingredients of recipes that were saved before metric amounts existed again, once.
 * That costs 1 Spoonacular point, and half a point for every recipe after the first one.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MetricAmountsBackfill {
    // One day of the free plan has 50 points, and visitors need some too
    static final int MAX_RECIPES = 40;

    private final RecipeRepository recipeRepository;
    private final SpoonacularService spoonacularService;

    @Async
    @EventListener(ApplicationReadyEvent.class)
    public void fillIn() {
        List<Long> ids = recipeRepository.findIdsWithoutMetricAmounts().stream().limit(MAX_RECIPES).toList();
        if (ids.isEmpty()) return;

        List<DetailedRecipe> recipes;
        try {
            recipes = load(ids);
        } catch (RuntimeException e) {
            log.warn("Could not load metric amounts, trying again at the next start: {}", e.getMessage());
            return;
        }

        for (Long id : ids) {
            recipes.stream()
                    .filter(recipe -> id.equals(recipe.getExternalId()))
                    .filter(recipe -> recipe.getIngredients() != null && !recipe.getIngredients().isEmpty())
                    .findFirst()
                    .ifPresentOrElse(
                            recipe -> recipeRepository.replaceIngredients(id, recipe.getIngredients()),
                            // Otherwise every start would ask for it again
                            () -> recipeRepository.useSameAmountsAsMetric(id));
        }
        log.info("Added metric amounts to {} saved recipes", ids.size());
    }

    private List<DetailedRecipe> load(List<Long> ids) {
        try {
            return spoonacularService.getBulkRecipesByIds(ids);
        } catch (ResponseStatusException e) {
            // None of them exist any more
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) return List.of();
            throw e;
        }
    }
}
