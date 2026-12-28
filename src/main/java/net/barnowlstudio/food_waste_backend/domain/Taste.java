package net.barnowlstudio.food_waste_backend.domain;

import java.util.List;

public record Taste(
        List<Cuisine> cuisines,
        Diet diet,
        List<Intolerance> intolerances,
        List<String> dislikedIngredients,
        // Whether the user allows us to store the intolerances, which are health data
        boolean allergyConsent
) {
    public static final Taste EMPTY = new Taste(List.of(), null, List.of(), List.of(), false);

    public boolean isEmpty() {
        return equals(EMPTY);
    }

    /** Without allergies there is nothing to allow, so then the permission ends as well. */
    public Taste withoutUnusedConsent() {
        return new Taste(cuisines, diet, intolerances, dislikedIngredients, allergyConsent && !intolerances.isEmpty());
    }

    /** Only what the user can't or won't eat, which has to apply to every recipe. */
    public Taste withoutCuisines() {
        return new Taste(List.of(), diet, intolerances, dislikedIngredients, allergyConsent);
    }
}
