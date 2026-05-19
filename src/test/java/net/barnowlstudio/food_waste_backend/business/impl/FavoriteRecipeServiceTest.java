package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.business.SpoonacularService;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.persistence.FavoriteRepository;
import net.barnowlstudio.food_waste_backend.persistence.RecipeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FavoriteRecipeServiceTest {

    @Mock
    private FavoriteRepository favoriteRepository;

    @Mock
    private RecipeRepository recipeRepository;

    @Mock
    private SpoonacularService spoonacularService;

    @InjectMocks
    private FavoriteRecipeServiceImpl favoriteRecipeService;

    // --- GET FAVORITES ---

    @Test
    void getFavorites_ShouldReturnList_WhenEmailIsValid() {
        String email = "test@email.com";
        List<DetailedRecipe> favorites = List.of(
                DetailedRecipe.builder().externalId(1L).title("Pasta").build()
        );

        when(favoriteRepository.getFavorites(email)).thenReturn(favorites);

        List<DetailedRecipe> result = favoriteRecipeService.getFavorites(email);

        assertEquals(favorites, result);
        verify(favoriteRepository).getFavorites(email);
        verifyNoInteractions(spoonacularService, recipeRepository);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void getFavorites_ShouldThrowIllegalArgumentException_WhenEmailIsInvalid(String email) {
        assertThrows(IllegalArgumentException.class, () -> favoriteRecipeService.getFavorites(email));
        verifyNoInteractions(favoriteRepository, spoonacularService, recipeRepository);
    }

    // --- ADD FAVORITE ---

    @Test
    void addFavorite_ShouldUseCachedRecipe_WhenRecipeExistsLocally() {
        String email = "test@email.com";
        Long externalId = 100L;
        DetailedRecipe cached = DetailedRecipe.builder().externalId(externalId).title("Pasta").build();

        when(recipeRepository.findByExternalRecipeId(externalId)).thenReturn(cached);
        when(favoriteRepository.addFavorite(email, cached)).thenReturn(cached);

        DetailedRecipe result = favoriteRecipeService.addFavorite(email, externalId);

        assertEquals(cached, result);
        verifyNoInteractions(spoonacularService); // key: Spoonacular not called
    }

    @Test
    void addFavorite_ShouldFetchFromSpoonacular_WhenRecipeNotCached() {
        String email = "test@email.com";
        Long externalId = 100L;
        DetailedRecipe fetched = DetailedRecipe.builder().externalId(externalId).title("Pasta").build();

        when(recipeRepository.findByExternalRecipeId(externalId)).thenReturn(null);
        when(spoonacularService.getBulkRecipesByIds(List.of(externalId))).thenReturn(List.of(fetched));
        when(favoriteRepository.addFavorite(email, fetched)).thenReturn(fetched);

        DetailedRecipe result = favoriteRecipeService.addFavorite(email, externalId);

        assertEquals(fetched, result);
        verify(spoonacularService).getBulkRecipesByIds(List.of(externalId));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void addFavorite_ShouldThrowIllegalArgumentException_WhenEmailIsInvalid(String email) {
        assertThrows(IllegalArgumentException.class, () -> favoriteRecipeService.addFavorite(email, 100L));
        verifyNoInteractions(favoriteRepository, spoonacularService, recipeRepository);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -1})
    void addFavorite_ShouldThrowIllegalArgumentException_WhenExternalIdIsInvalid(Long externalId) {
        assertThrows(IllegalArgumentException.class, () -> favoriteRecipeService.addFavorite("test@email.com", externalId));
        verifyNoInteractions(favoriteRepository, spoonacularService, recipeRepository);
    }

    // --- REMOVE FAVORITE ---

    @Test
    void removeFavorite_ShouldDelegateToRepository_WhenInputIsValid() {
        String email = "test@email.com";
        Long externalId = 100L;

        favoriteRecipeService.removeFavorite(email, externalId);

        verify(favoriteRepository).removeFavorite(email, externalId);
        verifyNoInteractions(spoonacularService, recipeRepository);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void removeFavorite_ShouldThrowIllegalArgumentException_WhenEmailIsInvalid(String email) {
        assertThrows(IllegalArgumentException.class, () -> favoriteRecipeService.removeFavorite(email, 100L));
        verifyNoInteractions(favoriteRepository, spoonacularService, recipeRepository);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -1})
    void removeFavorite_ShouldThrowIllegalArgumentException_WhenExternalIdIsInvalid(Long externalId) {
        assertThrows(IllegalArgumentException.class, () -> favoriteRecipeService.removeFavorite("test@email.com", externalId));
        verifyNoInteractions(favoriteRepository, spoonacularService, recipeRepository);
    }
}
