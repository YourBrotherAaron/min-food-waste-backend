package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.business.SpoonacularService;
import net.barnowlstudio.food_waste_backend.business.TasteService;
import net.barnowlstudio.food_waste_backend.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.LongStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecipeRecommendationServiceTest {
    private static final Taste TASTE = new Taste(
            List.of(Cuisine.ITALIAN), Diet.VEGAN, List.of(Intolerance.PEANUT), List.of("olives"), true);
    private static final Taste ANY_CUISINE = new Taste(
            List.of(), Diet.VEGAN, List.of(Intolerance.PEANUT), List.of("olives"), true);

    @Mock
    private SpoonacularService spoonacularService;

    @Mock
    private TasteService tasteService;

    @InjectMocks
    private RecipeRecommendationServiceImpl service;

    @BeforeEach
    void setUp() {
        lenient().when(tasteService.getTaste(1L)).thenReturn(TASTE);
    }

    @Test
    void getRecipes_ShouldReturnPopularRecipes_WhenNoTasteIsFilledIn() {
        when(tasteService.getTaste(1L)).thenReturn(Taste.EMPTY);
        when(spoonacularService.getPopularRecipes(Taste.EMPTY, 0, 50)).thenReturn(recipes(1, 50));

        assertEquals(ids(1, 50), idsOf(service.getRecipes(1L)));
        verifyNoMoreInteractions(spoonacularService);
    }

    @Test
    void getRecipes_ShouldPutASurpriseAfterEveryFourMatches_MostLikedFirst() {
        // Recipe 40 has the most likes, and comes last
        when(spoonacularService.getRandomRecipes(TASTE, 40)).thenReturn(recipes(1, 40));
        when(spoonacularService.getPopularRecipes(eq(ANY_CUISINE), intThat(o -> o >= 0 && o <= 40), eq(10)))
                .thenReturn(recipes(101, 110));

        List<Long> result = idsOf(service.getRecipes(1L));

        assertEquals(50, result.size());
        assertEquals(List.of(40L, 39L, 38L, 37L, 101L, 36L, 35L, 34L, 33L, 102L), result.subList(0, 10));
        verify(spoonacularService, never()).getRandomRecipes(eq(ANY_CUISINE), anyInt());
    }

    @Test
    void getRecipes_ShouldOnlyDropTheCuisines_WhenTooFewRecipesMatch() {
        when(spoonacularService.getRandomRecipes(TASTE, 40)).thenReturn(recipes(1, 6));
        when(spoonacularService.getRandomRecipes(ANY_CUISINE, 34)).thenReturn(recipes(4, 37));
        when(spoonacularService.getPopularRecipes(eq(ANY_CUISINE), anyInt(), eq(10))).thenReturn(List.of());

        List<Long> result = idsOf(service.getRecipes(1L));

        assertEquals(List.of(6L, 5L, 4L, 3L, 2L, 1L, 37L), result.subList(0, 7));
        assertEquals(37, result.size(), "4, 5 and 6 are only shown once");
    }

    @Test
    void getRecipes_ShouldShowWhatItHas_WhenTheDailyLimitIsReachedHalfway() {
        when(spoonacularService.getRandomRecipes(TASTE, 40)).thenReturn(recipes(1, 40));
        when(spoonacularService.getPopularRecipes(any(), anyInt(), anyInt())).thenThrow(limitReached());

        assertEquals(40, service.getRecipes(1L).size());
    }

    @Test
    void getRecipes_ShouldFail_WhenThereIsNothingToShow() {
        when(spoonacularService.getRandomRecipes(TASTE, 40)).thenReturn(List.of());
        when(spoonacularService.getRandomRecipes(ANY_CUISINE, 40)).thenThrow(limitReached());

        assertThrows(ResponseStatusException.class, () -> service.getRecipes(1L));
    }

    @Test
    void getRecipes_ShouldAcceptRecipesWithoutLikes() {
        Recipe unknown = Recipe.builder().id(99L).build();
        when(spoonacularService.getRandomRecipes(TASTE, 40))
                .thenReturn(Stream.concat(Stream.of(unknown), recipes(1, 39).stream()).toList());
        when(spoonacularService.getPopularRecipes(any(), anyInt(), anyInt())).thenReturn(List.of());

        assertEquals(99L, service.getRecipes(1L).getLast().getId());
    }

    private static ResponseStatusException limitReached() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Recipe service daily limit reached");
    }

    // The likes are the same as the id
    private static List<Recipe> recipes(int from, int to) {
        return LongStream.rangeClosed(from, to)
                .mapToObj(id -> Recipe.builder().id(id).likes((int) id).build())
                .toList();
    }

    private static List<Long> ids(int from, int to) {
        return LongStream.rangeClosed(from, to).boxed().toList();
    }

    private static List<Long> idsOf(List<Recipe> recipes) {
        return recipes.stream().map(Recipe::getId).toList();
    }
}
