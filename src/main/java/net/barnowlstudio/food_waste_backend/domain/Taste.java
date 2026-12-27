package net.barnowlstudio.food_waste_backend.domain;

import java.util.List;

public record Taste(
        List<Cuisine> cuisines,
        Diet diet,
        List<Intolerance> intolerances,
        List<String> dislikedIngredients
) {
    public static final Taste EMPTY = new Taste(List.of(), null, List.of(), List.of());

    public boolean isEmpty() {
        return equals(EMPTY);
    }

    /** Only what the user can't or won't eat, which has to apply to every recipe. */
    public Taste withoutCuisines() {
        return new Taste(List.of(), diet, intolerances, dislikedIngredients);
    }
}
