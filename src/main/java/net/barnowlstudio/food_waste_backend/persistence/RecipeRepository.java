package net.barnowlstudio.food_waste_backend.persistence;

import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.domain.Ingredient;

import java.util.List;

public interface RecipeRepository {
    DetailedRecipe findByExternalRecipeId(Long externalId);

    /** The external ids of recipes that were saved before metric amounts existed. */
    List<Long> findIdsWithoutMetricAmounts();

    void replaceIngredients(Long externalId, List<Ingredient> ingredients);

    /** For recipes without metric amounts to be found: shows the amounts they already have. */
    void useSameAmountsAsMetric(Long externalId);
}
