package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.dto.external.SpoonacularComplexSearchResponse;
import net.barnowlstudio.food_waste_backend.dto.external.SpoonacularDetailedRecipeResponse;
import net.barnowlstudio.food_waste_backend.dto.external.SpoonacularRecipeResponse;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.RecipeResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.*;

@ExtendWith(MockitoExtension.class)
class SpoonacularServiceTest {

    @Mock
    private RestTemplate restTemplate;

    private SpoonacularServiceImpl spoonacularService;

    @BeforeEach
    void setUp() {
        spoonacularService = new SpoonacularServiceImpl(restTemplate);

        ReflectionTestUtils.setField(spoonacularService, "apiKey", "test-api-key");
        ReflectionTestUtils.setField(spoonacularService, "pageSize", 30);
    }

    // --- GET RECIPES ---

    @Test
    void getRecipes_ShouldReturnRecipes_WhenSpoonacularReturnsResults() {
        // Arrange
        SpoonacularRecipeResponse recipe = new SpoonacularRecipeResponse();
        recipe.setId(1L);
        recipe.setTitle("Spaghetti");

        SpoonacularComplexSearchResponse response = new SpoonacularComplexSearchResponse();
        response.setResults(List.of(recipe));

        when(restTemplate.getForObject(anyString(), eq(SpoonacularComplexSearchResponse.class)))
                .thenReturn(response);

        // Act
        List<RecipeResponse> result = spoonacularService.getRecipes();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.getFirst().getId());
        assertEquals("Spaghetti", result.getFirst().getTitle());

        verify(restTemplate).getForObject(
                contains("/recipes/complexSearch?apiKey=test-api-key&number=30&sort=random"),
                eq(SpoonacularComplexSearchResponse.class)
        );
    }

    @Test
    void getRecipes_ShouldThrowBadGateway_WhenSpoonacularResponseIsNull() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(SpoonacularComplexSearchResponse.class)))
                .thenReturn(null);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getRecipes()
        );

        // Assert
        assertEquals(BAD_GATEWAY, exception.getStatusCode());
    }

    @Test
    void getRecipes_ShouldThrowBadGateway_WhenResultsAreNull() {
        // Arrange
        SpoonacularComplexSearchResponse response = new SpoonacularComplexSearchResponse();
        response.setResults(null);

        when(restTemplate.getForObject(anyString(), eq(SpoonacularComplexSearchResponse.class)))
                .thenReturn(response);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getRecipes()
        );

        // Assert
        assertEquals(BAD_GATEWAY, exception.getStatusCode());
    }

    // --- GET RECIPE BY ID ---

    @Test
    void getRecipeById_ShouldReturnRecipe_WhenRecipeExists() {
        // Arrange
        SpoonacularRecipeResponse response = new SpoonacularRecipeResponse();
        response.setId(1L);
        response.setTitle("Pasta");

        when(restTemplate.getForObject(contains("/recipes/1/information"), eq(SpoonacularRecipeResponse.class)))
                .thenReturn(response);

        // Act
        RecipeResponse result = spoonacularService.getRecipeById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Pasta", result.getTitle());
    }

    @Test
    void getRecipeById_ShouldThrowNotFound_WhenRecipeDoesNotExist() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(SpoonacularRecipeResponse.class)))
                .thenReturn(null);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getRecipeById(999L)
        );

        // Assert
        assertEquals(NOT_FOUND, exception.getStatusCode());
    }

    // --- GET BULK RECIPES BY IDS ---

    @Test
    void getBulkRecipesByIds_ShouldReturnDetailedRecipes_WhenRecipesExist() {
        // Arrange
        SpoonacularDetailedRecipeResponse recipe = new SpoonacularDetailedRecipeResponse();
        recipe.setId(1L);
        recipe.setTitle("Pasta");
        recipe.setImage("https://example.com/pasta.jpg");
        recipe.setReadyInMinutes(20L);
        recipe.setServings(2L);
        recipe.setSummary("Simple pasta");

        when(restTemplate.getForObject(
                contains("/recipes/informationBulk?ids=1&apiKey=test-api-key"),
                eq(SpoonacularDetailedRecipeResponse[].class)
        )).thenReturn(new SpoonacularDetailedRecipeResponse[]{recipe});

        // Act
        List<DetailedRecipe> result = spoonacularService.getBulkRecipesByIds(List.of(1L));

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());

        DetailedRecipe detailedRecipe = result.getFirst();
        assertEquals(1L, detailedRecipe.getExternalId());
        assertEquals("Pasta", detailedRecipe.getTitle());
        assertEquals("https://example.com/pasta.jpg", detailedRecipe.getImageUrl());
        assertEquals(20, detailedRecipe.getReadyInMinutes());
        assertEquals(2, detailedRecipe.getServings());
        assertEquals("Simple pasta", detailedRecipe.getSummary());
        assertNotNull(detailedRecipe.getInstructions());
        assertTrue(detailedRecipe.getInstructions().isEmpty());
        assertNotNull(detailedRecipe.getIngredients());
        assertTrue(detailedRecipe.getIngredients().isEmpty());
    }

    @Test
    void getBulkRecipesByIds_ShouldReturnEmptyInstructionAndIngredientLists_WhenNestedValuesAreNull() {
        // Arrange
        SpoonacularDetailedRecipeResponse recipe = new SpoonacularDetailedRecipeResponse();
        recipe.setId(1L);
        recipe.setTitle("Pasta");
        recipe.setAnalyzedInstructions(null);
        recipe.setExtendedIngredients(null);

        when(restTemplate.getForObject(anyString(), eq(SpoonacularDetailedRecipeResponse[].class)))
                .thenReturn(new SpoonacularDetailedRecipeResponse[]{recipe});

        // Act
        List<DetailedRecipe> result = spoonacularService.getBulkRecipesByIds(List.of(1L));

        // Assert
        assertNotNull(result.getFirst().getInstructions());
        assertTrue(result.getFirst().getInstructions().isEmpty());
        assertNotNull(result.getFirst().getIngredients());
        assertTrue(result.getFirst().getIngredients().isEmpty());
    }

    @Test
    void getBulkRecipesByIds_ShouldThrowBadRequest_WhenRecipeIdsAreNull() {
        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getBulkRecipesByIds(null)
        );

        // Assert
        assertEquals(BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(restTemplate);
    }

    @Test
    void getBulkRecipesByIds_ShouldThrowBadRequest_WhenRecipeIdsAreEmpty() {
        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getBulkRecipesByIds(List.of())
        );

        // Assert
        assertEquals(BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(restTemplate);
    }

    @Test
    void getBulkRecipesByIds_ShouldThrowNotFound_WhenResponseIsNull() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(SpoonacularDetailedRecipeResponse[].class)))
                .thenReturn(null);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getBulkRecipesByIds(List.of(1L))
        );

        // Assert
        assertEquals(NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void getBulkRecipesByIds_ShouldThrowNotFound_WhenResponseIsEmpty() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(SpoonacularDetailedRecipeResponse[].class)))
                .thenReturn(new SpoonacularDetailedRecipeResponse[0]);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getBulkRecipesByIds(List.of(1L))
        );

        // Assert
        assertEquals(NOT_FOUND, exception.getStatusCode());
    }

    // --- GET RECIPES BY NAME ---

    @Test
    void getRecipesByName_ShouldReturnRecipes_WhenSpoonacularReturnsResults() {
        // Arrange
        SpoonacularRecipeResponse recipe = new SpoonacularRecipeResponse();
        recipe.setId(2L);
        recipe.setTitle("Pasta Carbonara");

        SpoonacularComplexSearchResponse response = new SpoonacularComplexSearchResponse();
        response.setResults(List.of(recipe));

        when(restTemplate.getForObject(
                contains("query=pasta"),
                eq(SpoonacularComplexSearchResponse.class)
        )).thenReturn(response);

        // Act
        List<RecipeResponse> result = spoonacularService.getRecipesByName("pasta");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(2L, result.getFirst().getId());
        assertEquals("Pasta Carbonara", result.getFirst().getTitle());
    }

    @Test
    void getRecipesByName_ShouldThrowBadGateway_WhenSpoonacularResponseIsNull() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(SpoonacularComplexSearchResponse.class)))
                .thenReturn(null);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getRecipesByName("pasta")
        );

        // Assert
        assertEquals(BAD_GATEWAY, exception.getStatusCode());
    }

    @Test
    void getRecipesByName_ShouldThrowBadGateway_WhenResultsAreNull() {
        // Arrange
        SpoonacularComplexSearchResponse response = new SpoonacularComplexSearchResponse();
        response.setResults(null);

        when(restTemplate.getForObject(anyString(), eq(SpoonacularComplexSearchResponse.class)))
                .thenReturn(response);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getRecipesByName("pasta")
        );

        // Assert
        assertEquals(BAD_GATEWAY, exception.getStatusCode());
    }
}
