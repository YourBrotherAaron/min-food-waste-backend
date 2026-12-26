package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.RecipeRecommendationService;
import net.barnowlstudio.food_waste_backend.business.SpoonacularService;
import net.barnowlstudio.food_waste_backend.business.TasteService;
import net.barnowlstudio.food_waste_backend.domain.Recipe;
import net.barnowlstudio.food_waste_backend.domain.Taste;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class RecipeRecommendationServiceImpl implements RecipeRecommendationService {

    private static final int MATCHING = 40;
    private static final int SURPRISES = 10;
    // Surprises come from the 50 most liked recipes. Further down, recipes have hardly any likes.
    private static final int MAX_SURPRISE_OFFSET = 40;
    private static final int SEARCH_RESULTS = 20;

    private static final Comparator<Recipe> MOST_LIKED_FIRST =
            Comparator.comparing(Recipe::getLikes, Comparator.nullsFirst(Comparator.naturalOrder())).reversed();

    private final SpoonacularService spoonacularService;
    private final TasteService tasteService;

    @Override
    public List<Recipe> getRecipes(Long userId) {
        Taste taste = tasteService.getTaste(userId);
        if (taste.isEmpty()) {
            return spoonacularService.getPopularRecipes(taste, 0, MATCHING + SURPRISES);
        }

        Taste anyCuisine = taste.withoutCuisines();
        List<Recipe> matching = mostLikedFirst(spoonacularService.getRandomRecipes(taste, MATCHING));

        if (matching.size() < MATCHING && !taste.cuisines().isEmpty()) {
            int missing = MATCHING - matching.size();
            matching.addAll(mostLikedFirst(
                    ifAvailable(matching, () -> spoonacularService.getRandomRecipes(anyCuisine, missing))));
        }

        int offset = ThreadLocalRandom.current().nextInt(MAX_SURPRISE_OFFSET + 1);
        List<Recipe> surprises =
                ifAvailable(matching, () -> spoonacularService.getPopularRecipes(anyCuisine, offset, SURPRISES));

        return mix(matching, surprises);
    }

    @Override
    public List<Recipe> searchRecipes(Long userId, String name) {
        Taste taste = tasteService.getTaste(userId).withoutCuisines();
        return spoonacularService.getRecipesByName(name, taste, SEARCH_RESULTS);
    }

    private List<Recipe> mostLikedFirst(List<Recipe> recipes) {
        List<Recipe> sorted = new ArrayList<>(recipes);
        sorted.sort(MOST_LIKED_FIRST);
        return sorted;
    }

    // Extra recipes are nice to have: when the daily limit is reached halfway, show what we already paid for
    private List<Recipe> ifAvailable(List<Recipe> alreadyFound, Supplier<List<Recipe>> extra) {
        try {
            return extra.get();
        } catch (ResponseStatusException ex) {
            if (alreadyFound.isEmpty()) {
                throw ex;
            }
            return List.of();
        }
    }

    /** Puts a surprise after every four matching recipes and leaves out duplicates. */
    private List<Recipe> mix(List<Recipe> matching, List<Recipe> surprises) {
        Map<Long, Recipe> mixed = new LinkedHashMap<>();
        Iterator<Recipe> surprise = surprises.iterator();
        for (int i = 0; i < matching.size(); i++) {
            Recipe recipe = matching.get(i);
            mixed.putIfAbsent(recipe.getId(), recipe);
            if (i % 4 == 3 && surprise.hasNext()) {
                Recipe next = surprise.next();
                mixed.putIfAbsent(next.getId(), next);
            }
        }
        surprise.forEachRemaining(recipe -> mixed.putIfAbsent(recipe.getId(), recipe));
        return List.copyOf(mixed.values());
    }
}
