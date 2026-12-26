package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.business.SpoonacularService;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.persistence.FavoriteRepository;
import net.barnowlstudio.food_waste_backend.persistence.RecipeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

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

    @Test
    void getFavorites_ShouldReturnList_WhenUserIdIsValid() {
        Long userId = 7L;
        List<DetailedRecipe> favorites = List.of(
                DetailedRecipe.builder().externalId(1L).title("Pasta").build()
        );

        when(favoriteRepository.getFavorites(userId)).thenReturn(favorites);

        List<DetailedRecipe> result = favoriteRecipeService.getFavorites(userId);

        assertEquals(favorites, result);
        verify(favoriteRepository).getFavorites(userId);
        verifyNoInteractions(spoonacularService, recipeRepository);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -1})
    void getFavorites_ShouldThrowIllegalArgumentException_WhenUserIdIsInvalid(Long userId) {
        assertThrows(IllegalArgumentException.class, () -> favoriteRecipeService.getFavorites(userId));
        verifyNoInteractions(favoriteRepository, spoonacularService, recipeRepository);
    }

    @Test
    void addFavorite_ShouldUseCachedRecipe_WhenRecipeExistsLocally() {
        Long userId = 7L;
        Long externalId = 1L;
        DetailedRecipe cached = DetailedRecipe.builder().externalId(externalId).title("Pasta").build();

        when(favoriteRepository.isFavorited(userId, externalId)).thenReturn(false);
        when(recipeRepository.findByExternalRecipeId(externalId)).thenReturn(cached);
        when(favoriteRepository.addFavorite(userId, cached)).thenReturn(cached);

        DetailedRecipe result = favoriteRecipeService.addFavorite(userId, externalId);

        assertEquals(cached, result);
        verifyNoInteractions(spoonacularService);
    }

    @Test
    void addFavorite_ShouldFetchFromSpoonacular_WhenRecipeNotCached() {
        Long userId = 7L;
        Long externalId = 1L;
        DetailedRecipe fetched = DetailedRecipe.builder().externalId(externalId).title("Pasta").build();

        when(favoriteRepository.isFavorited(userId, externalId)).thenReturn(false);
        when(recipeRepository.findByExternalRecipeId(externalId)).thenReturn(null);
        when(spoonacularService.getBulkRecipesByIds(List.of(externalId))).thenReturn(List.of(fetched));
        when(favoriteRepository.addFavorite(userId, fetched)).thenReturn(fetched);

        DetailedRecipe result = favoriteRecipeService.addFavorite(userId, externalId);

        assertEquals(fetched, result);
        verify(spoonacularService).getBulkRecipesByIds(List.of(externalId));
    }

    @Test
    void addFavorite_ShouldThrowConflict_WhenRecipeAlreadyFavorited() {
        Long userId = 7L;
        Long externalId = 1L;

        when(favoriteRepository.isFavorited(userId, externalId)).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> favoriteRecipeService.addFavorite(userId, externalId));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(favoriteRepository, never()).addFavorite(any(), any());
        verifyNoInteractions(recipeRepository, spoonacularService);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -1})
    void addFavorite_ShouldThrowIllegalArgumentException_WhenUserIdIsInvalid(Long userId) {
        assertThrows(IllegalArgumentException.class, () -> favoriteRecipeService.addFavorite(userId, 100L));
        verifyNoInteractions(favoriteRepository, spoonacularService, recipeRepository);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -1})
    void addFavorite_ShouldThrowIllegalArgumentException_WhenExternalIdIsInvalid(Long externalId) {
        assertThrows(IllegalArgumentException.class, () -> favoriteRecipeService.addFavorite(7L, externalId));
        verifyNoInteractions(favoriteRepository, spoonacularService, recipeRepository);
    }

    @Test
    void removeFavorite_ShouldDelegateToRepository_WhenInputIsValid() {
        Long userId = 7L;
        Long externalId = 1L;

        when(favoriteRepository.isFavorited(userId, externalId)).thenReturn(true);

        favoriteRecipeService.removeFavorite(userId, externalId);

        verify(favoriteRepository).removeFavorite(userId, externalId);
        verifyNoInteractions(spoonacularService, recipeRepository);
    }

    @Test
    void removeFavorite_ShouldThrowNotFound_WhenFavoriteDoesNotExist() {
        Long userId = 7L;
        Long externalId = 1L;

        when(favoriteRepository.isFavorited(userId, externalId)).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> favoriteRecipeService.removeFavorite(userId, externalId));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(favoriteRepository, never()).removeFavorite(any(), any());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -1})
    void removeFavorite_ShouldThrowIllegalArgumentException_WhenUserIdIsInvalid(Long userId) {
        assertThrows(IllegalArgumentException.class, () -> favoriteRecipeService.removeFavorite(userId, 100L));
        verifyNoInteractions(favoriteRepository, spoonacularService, recipeRepository);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -1})
    void removeFavorite_ShouldThrowIllegalArgumentException_WhenExternalIdIsInvalid(Long externalId) {
        assertThrows(IllegalArgumentException.class, () -> favoriteRecipeService.removeFavorite(7L, externalId));
        verifyNoInteractions(favoriteRepository, spoonacularService, recipeRepository);
    }
}
