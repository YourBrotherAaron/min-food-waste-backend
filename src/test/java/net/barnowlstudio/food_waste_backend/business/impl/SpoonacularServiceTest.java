package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.domain.Cuisine;
import net.barnowlstudio.food_waste_backend.domain.Diet;
import net.barnowlstudio.food_waste_backend.domain.Intolerance;
import net.barnowlstudio.food_waste_backend.domain.Recipe;
import net.barnowlstudio.food_waste_backend.domain.Taste;
import net.barnowlstudio.food_waste_backend.mapper.SpoonacularRecipeMapper;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.dto.external.SpoonacularComplexSearchResponse;
import net.barnowlstudio.food_waste_backend.dto.external.SpoonacularDetailedRecipeResponse;
import net.barnowlstudio.food_waste_backend.dto.external.SpoonacularRecipeResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;

@ExtendWith(MockitoExtension.class)
class SpoonacularServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private SpoonacularRecipeMapper spoonacularRecipeMapper;

    private SpoonacularServiceImpl spoonacularService;

    @BeforeEach
    void setUp() {
        spoonacularService = new SpoonacularServiceImpl(restTemplate, spoonacularRecipeMapper);
        ReflectionTestUtils.setField(spoonacularService, "apiKey", "test-api-key");
    }

    @Test
    void getRandomRecipes_ShouldReturnRecipes_WhenSpoonacularReturnsResults() {
        // Arrange
        SpoonacularRecipeResponse recipe = new SpoonacularRecipeResponse();
        recipe.setId(1L);
        recipe.setTitle("Spaghetti");

        SpoonacularComplexSearchResponse response = new SpoonacularComplexSearchResponse();
        response.setResults(List.of(recipe));

        Recipe recipeResponse = Recipe.builder()
                .id(1L)
                .title("Spaghetti")
                .build();

        when(restTemplate.getForObject(any(URI.class), eq(SpoonacularComplexSearchResponse.class)))
                .thenReturn(response);

        when(spoonacularRecipeMapper.toRecipe(recipe))
                .thenReturn(recipeResponse);

        // Act
        List<Recipe> result = spoonacularService.getRandomRecipes(Taste.EMPTY, 30);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.getFirst().getId());
        assertEquals("Spaghetti", result.getFirst().getTitle());

        String capturedUrl = searchedUrl();

        assertAll(
                () -> assertTrue(capturedUrl.contains("/recipes/complexSearch")),
                () -> assertTrue(capturedUrl.contains("apiKey=test-api-key")),
                () -> assertTrue(capturedUrl.contains("number=30")),
                () -> assertTrue(capturedUrl.contains("sort=random")),
                () -> assertTrue(capturedUrl.contains("addRecipeInformation=true")),
                () -> assertTrue(capturedUrl.contains("fillIngredients=true")),
                () -> assertTrue(capturedUrl.contains("type=main%20course"))
        );

        verify(spoonacularRecipeMapper).toRecipe(recipe);
    }

    @Test
    void getRandomRecipes_ShouldThrowBadGateway_WhenSpoonacularResponseIsNull() {
        // Arrange
        when(restTemplate.getForObject(any(URI.class), eq(SpoonacularComplexSearchResponse.class)))
                .thenReturn(null);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getRandomRecipes(Taste.EMPTY, 30)
        );

        // Assert
        assertEquals(BAD_GATEWAY, exception.getStatusCode());
        verifyNoInteractions(spoonacularRecipeMapper);
    }

    @Test
    void getRandomRecipes_ShouldThrowBadGateway_WhenResultsAreNull() {
        // Arrange
        SpoonacularComplexSearchResponse response = new SpoonacularComplexSearchResponse();
        response.setResults(null);

        when(restTemplate.getForObject(any(URI.class), eq(SpoonacularComplexSearchResponse.class)))
                .thenReturn(response);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getRandomRecipes(Taste.EMPTY, 30)
        );

        // Assert
        assertEquals(BAD_GATEWAY, exception.getStatusCode());
        verifyNoInteractions(spoonacularRecipeMapper);
    }

    @Test
    void getRandomRecipes_ShouldThrowServiceUnavailable_WhenSpoonacularDailyLimitReached() {
        // Arrange
        when(restTemplate.getForObject(any(URI.class), eq(SpoonacularComplexSearchResponse.class)))
                .thenThrow(new HttpClientErrorException(PAYMENT_REQUIRED));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getRandomRecipes(Taste.EMPTY, 30)
        );

        // Assert
        assertEquals(SERVICE_UNAVAILABLE, exception.getStatusCode());
        assertEquals("Recipe service daily limit reached", exception.getReason());

        verifyNoInteractions(spoonacularRecipeMapper);
    }

    @Test
    void getRandomRecipes_ShouldThrowBadGateway_WhenSpoonacularReturnsClientErrorOtherThanPaymentRequired() {
        // Arrange
        when(restTemplate.getForObject(any(URI.class), eq(SpoonacularComplexSearchResponse.class)))
                .thenThrow(new HttpClientErrorException(BAD_REQUEST));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getRandomRecipes(Taste.EMPTY, 30)
        );

        // Assert
        assertEquals(BAD_GATEWAY, exception.getStatusCode());
        assertEquals("Failed to fetch recipes from Spoonacular", exception.getReason());

        verifyNoInteractions(spoonacularRecipeMapper);
    }

    @Test
    void getRecipeById_ShouldReturnRecipe_WhenRecipeExists() {
        // Arrange
        SpoonacularRecipeResponse response = new SpoonacularRecipeResponse();
        response.setId(1L);
        response.setTitle("Pasta");

        Recipe recipeResponse = Recipe.builder()
                .id(1L)
                .title("Pasta")
                .build();

        when(restTemplate.getForObject(
                contains("/recipes/1/information"),
                eq(SpoonacularRecipeResponse.class)
        )).thenReturn(response);

        when(spoonacularRecipeMapper.toRecipe(response))
                .thenReturn(recipeResponse);

        // Act
        Recipe result = spoonacularService.getRecipeById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Pasta", result.getTitle());

        verify(spoonacularRecipeMapper).toRecipe(response);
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
        verifyNoInteractions(spoonacularRecipeMapper);
    }

    @Test
    void getRecipeById_ShouldThrowServiceUnavailable_WhenSpoonacularDailyLimitReached() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(SpoonacularRecipeResponse.class)))
                .thenThrow(new HttpClientErrorException(PAYMENT_REQUIRED));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getRecipeById(1L)
        );

        // Assert
        assertEquals(SERVICE_UNAVAILABLE, exception.getStatusCode());
        assertEquals("Recipe service daily limit reached", exception.getReason());
        verifyNoInteractions(spoonacularRecipeMapper);
    }

    @Test
    void getRecipeById_ShouldThrowBadGateway_WhenSpoonacularReturnsClientError() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(SpoonacularRecipeResponse.class)))
                .thenThrow(new HttpClientErrorException(BAD_REQUEST));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getRecipeById(1L)
        );

        // Assert
        assertEquals(BAD_GATEWAY, exception.getStatusCode());
        assertEquals("Failed to fetch recipes from Spoonacular", exception.getReason());
        verifyNoInteractions(spoonacularRecipeMapper);
    }

    @Test
    void getRecipesByName_ShouldThrowServiceUnavailable_WhenSpoonacularDailyLimitReached() {
        // Arrange
        when(restTemplate.getForObject(any(URI.class), eq(SpoonacularComplexSearchResponse.class)))
                .thenThrow(new HttpClientErrorException(PAYMENT_REQUIRED));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getRecipesByName("pasta", Taste.EMPTY, 20)
        );

        // Assert
        assertEquals(SERVICE_UNAVAILABLE, exception.getStatusCode());
        assertEquals("Recipe service daily limit reached", exception.getReason());

        verifyNoInteractions(spoonacularRecipeMapper);
    }

    @Test
    void getRecipesByName_ShouldThrowBadGateway_WhenSpoonacularReturnsClientErrorOtherThanPaymentRequired() {
        // Arrange
        when(restTemplate.getForObject(any(URI.class), eq(SpoonacularComplexSearchResponse.class)))
                .thenThrow(new HttpClientErrorException(BAD_REQUEST));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getRecipesByName("pasta", Taste.EMPTY, 20)
        );

        // Assert
        assertEquals(BAD_GATEWAY, exception.getStatusCode());
        assertEquals("Failed to fetch recipes from Spoonacular", exception.getReason());

        verifyNoInteractions(spoonacularRecipeMapper);
    }

    @Test
    void getBulkRecipesByIds_ShouldReturnDetailedRecipes_WhenRecipesExist() {
        // Arrange
        SpoonacularDetailedRecipeResponse spoonacularRecipe = new SpoonacularDetailedRecipeResponse();
        spoonacularRecipe.setId(1L);
        spoonacularRecipe.setTitle("Pasta");
        spoonacularRecipe.setImage("https://example.com/pasta.jpg");
        spoonacularRecipe.setReadyInMinutes(20L);
        spoonacularRecipe.setServings(2L);
        spoonacularRecipe.setSummary("Simple pasta");

        DetailedRecipe detailedRecipe = DetailedRecipe.builder()
                .externalId(1L)
                .title("Pasta")
                .imageUrl("https://example.com/pasta.jpg")
                .readyInMinutes(20L)
                .servings(2L)
                .summary("Simple pasta")
                .instructions(List.of())
                .ingredients(List.of())
                .build();

        when(restTemplate.getForObject(anyString(), eq(SpoonacularDetailedRecipeResponse[].class)))
                .thenReturn(new SpoonacularDetailedRecipeResponse[]{spoonacularRecipe});

        when(spoonacularRecipeMapper.toDetailedRecipe(spoonacularRecipe))
                .thenReturn(detailedRecipe);

        // Act
        List<DetailedRecipe> result = spoonacularService.getBulkRecipesByIds(List.of(1L));

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());

        DetailedRecipe resultRecipe = result.getFirst();
        assertEquals(1L, resultRecipe.getExternalId());
        assertEquals("Pasta", resultRecipe.getTitle());
        assertEquals("https://example.com/pasta.jpg", resultRecipe.getImageUrl());
        assertEquals(20L, resultRecipe.getReadyInMinutes());
        assertEquals(2L, resultRecipe.getServings());
        assertEquals("Simple pasta", resultRecipe.getSummary());
        assertNotNull(resultRecipe.getInstructions());
        assertTrue(resultRecipe.getInstructions().isEmpty());
        assertNotNull(resultRecipe.getIngredients());
        assertTrue(resultRecipe.getIngredients().isEmpty());

        ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        verify(restTemplate).getForObject(urlCaptor.capture(), eq(SpoonacularDetailedRecipeResponse[].class));
        String capturedUrl = urlCaptor.getValue();

        assertAll(
                () -> assertTrue(capturedUrl.contains("/recipes/informationBulk")),
                () -> assertTrue(capturedUrl.contains("ids=1")),
                () -> assertTrue(capturedUrl.contains("apiKey=test-api-key"))
        );

        verify(spoonacularRecipeMapper).toDetailedRecipe(spoonacularRecipe);
    }

    @Test
    void getBulkRecipesByIds_ShouldMapEveryReturnedRecipe_WhenMultipleRecipesExist() {
        // Arrange
        SpoonacularDetailedRecipeResponse firstRecipe = new SpoonacularDetailedRecipeResponse();
        firstRecipe.setId(1L);
        firstRecipe.setTitle("Pasta");

        SpoonacularDetailedRecipeResponse secondRecipe = new SpoonacularDetailedRecipeResponse();
        secondRecipe.setId(2L);
        secondRecipe.setTitle("Burger");

        DetailedRecipe firstDetailedRecipe = DetailedRecipe.builder()
                .externalId(1L)
                .title("Pasta")
                .build();

        DetailedRecipe secondDetailedRecipe = DetailedRecipe.builder()
                .externalId(2L)
                .title("Burger")
                .build();

        when(restTemplate.getForObject(anyString(), eq(SpoonacularDetailedRecipeResponse[].class)))
                .thenReturn(new SpoonacularDetailedRecipeResponse[]{firstRecipe, secondRecipe});

        when(spoonacularRecipeMapper.toDetailedRecipe(firstRecipe))
                .thenReturn(firstDetailedRecipe);

        when(spoonacularRecipeMapper.toDetailedRecipe(secondRecipe))
                .thenReturn(secondDetailedRecipe);

        // Act
        List<DetailedRecipe> result = spoonacularService.getBulkRecipesByIds(List.of(1L, 2L));

        // Assert
        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getExternalId());
        assertEquals("Pasta", result.get(0).getTitle());
        assertEquals(2L, result.get(1).getExternalId());
        assertEquals("Burger", result.get(1).getTitle());

        verify(spoonacularRecipeMapper).toDetailedRecipe(firstRecipe);
        verify(spoonacularRecipeMapper).toDetailedRecipe(secondRecipe);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void getBulkRecipesByIds_ShouldThrowBadRequest_WhenRecipeIdsAreInvalid(List<Long> recipeIds) {
        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getBulkRecipesByIds(recipeIds)
        );

        // Assert
        assertEquals(BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(restTemplate);
        verifyNoInteractions(spoonacularRecipeMapper);
    }

    @Test
    void getBulkRecipesByIds_ShouldThrowNotFound_WhenResponseIsNull() {
        // Arrange
        List<Long> recipeIds = List.of(1L);

        when(restTemplate.getForObject(anyString(), eq(SpoonacularDetailedRecipeResponse[].class)))
                .thenReturn(null);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getBulkRecipesByIds(recipeIds)
        );

        // Assert
        assertEquals(NOT_FOUND, exception.getStatusCode());
        verifyNoInteractions(spoonacularRecipeMapper);
    }

    @Test
    void getBulkRecipesByIds_ShouldThrowNotFound_WhenResponseIsEmpty() {
        // Arrange
        List<Long> recipeIds = List.of(1L);

        when(restTemplate.getForObject(anyString(), eq(SpoonacularDetailedRecipeResponse[].class)))
                .thenReturn(new SpoonacularDetailedRecipeResponse[0]);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getBulkRecipesByIds(recipeIds)
        );

        // Assert
        assertEquals(NOT_FOUND, exception.getStatusCode());
        verifyNoInteractions(spoonacularRecipeMapper);
    }

    @Test
    void getBulkRecipesByIds_ShouldThrowServiceUnavailable_WhenSpoonacularDailyLimitReached() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(SpoonacularDetailedRecipeResponse[].class)))
                .thenThrow(new HttpClientErrorException(PAYMENT_REQUIRED));

        List<Long> recipeIds = List.of(1L);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getBulkRecipesByIds(recipeIds)
        );

        // Assert
        assertEquals(SERVICE_UNAVAILABLE, exception.getStatusCode());
        assertEquals("Recipe service daily limit reached", exception.getReason());
        verifyNoInteractions(spoonacularRecipeMapper);
    }

    @Test
    void getBulkRecipesByIds_ShouldThrowBadGateway_WhenSpoonacularReturnsClientError() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(SpoonacularDetailedRecipeResponse[].class)))
                .thenThrow(new HttpClientErrorException(BAD_REQUEST));

        List<Long> recipeIds = List.of(1L);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getBulkRecipesByIds(recipeIds)
        );

        // Assert
        assertEquals(BAD_GATEWAY, exception.getStatusCode());
        assertEquals("Failed to fetch recipes from Spoonacular", exception.getReason());
        verifyNoInteractions(spoonacularRecipeMapper);
    }

    @Test
    void getRecipesByName_ShouldReturnRecipes_WhenSpoonacularReturnsResults() {
        // Arrange
        SpoonacularRecipeResponse recipe = new SpoonacularRecipeResponse();
        recipe.setId(2L);
        recipe.setTitle("Pasta Carbonara");

        SpoonacularComplexSearchResponse response = new SpoonacularComplexSearchResponse();
        response.setResults(List.of(recipe));

        Recipe recipeResponse = Recipe.builder()
                .id(2L)
                .title("Pasta Carbonara")
                .build();

        when(restTemplate.getForObject(
                uriContaining("query=pasta"),
                eq(SpoonacularComplexSearchResponse.class)
        )).thenReturn(response);

        when(spoonacularRecipeMapper.toRecipe(recipe))
                .thenReturn(recipeResponse);

        // Act
        List<Recipe> result = spoonacularService.getRecipesByName("pasta", Taste.EMPTY, 20);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(2L, result.getFirst().getId());
        assertEquals("Pasta Carbonara", result.getFirst().getTitle());

        verify(spoonacularRecipeMapper).toRecipe(recipe);
    }

    @Test
    void getRecipesByName_ShouldUrlEncodeQuery_WhenNameContainsSpaces() {
        // Arrange
        SpoonacularRecipeResponse recipe = new SpoonacularRecipeResponse();
        recipe.setId(3L);
        recipe.setTitle("Chicken Pasta");

        SpoonacularComplexSearchResponse response = new SpoonacularComplexSearchResponse();
        response.setResults(List.of(recipe));

        Recipe recipeResponse = Recipe.builder()
                .id(3L)
                .title("Chicken Pasta")
                .build();

        when(restTemplate.getForObject(
                uriContaining("query=chicken%20pasta"),
                eq(SpoonacularComplexSearchResponse.class)
        )).thenReturn(response);

        when(spoonacularRecipeMapper.toRecipe(recipe))
                .thenReturn(recipeResponse);

        // Act
        List<Recipe> result = spoonacularService.getRecipesByName("chicken pasta", Taste.EMPTY, 20);

        // Assert
        assertEquals(1, result.size());
        assertEquals(3L, result.getFirst().getId());
        assertEquals("Chicken Pasta", result.getFirst().getTitle());
    }

    @Test
    void getRecipesByName_ShouldThrowBadGateway_WhenSpoonacularResponseIsNull() {
        // Arrange
        when(restTemplate.getForObject(any(URI.class), eq(SpoonacularComplexSearchResponse.class)))
                .thenReturn(null);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getRecipesByName("pasta", Taste.EMPTY, 20)
        );

        // Assert
        assertEquals(BAD_GATEWAY, exception.getStatusCode());
        verifyNoInteractions(spoonacularRecipeMapper);
    }

    @Test
    void getRecipesByName_ShouldThrowBadGateway_WhenResultsAreNull() {
        // Arrange
        SpoonacularComplexSearchResponse response = new SpoonacularComplexSearchResponse();
        response.setResults(null);

        when(restTemplate.getForObject(any(URI.class), eq(SpoonacularComplexSearchResponse.class)))
                .thenReturn(response);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> spoonacularService.getRecipesByName("pasta", Taste.EMPTY, 20)
        );

        // Assert
        assertEquals(BAD_GATEWAY, exception.getStatusCode());
        verifyNoInteractions(spoonacularRecipeMapper);
    }

    @ParameterizedTest
    @ValueSource(strings = {" ", ""})
    void getRecipesByName_ShouldSearchWithoutQuery_WhenNameIsBlankOrEmpty(String name) {
        // Arrange
        SpoonacularRecipeResponse recipe = new SpoonacularRecipeResponse();
        recipe.setId(1L);
        recipe.setTitle("Spaghetti");

        SpoonacularComplexSearchResponse response = new SpoonacularComplexSearchResponse();
        response.setResults(List.of(recipe));

        Recipe recipeResponse = Recipe.builder()
                .id(1L)
                .title("Spaghetti")
                .build();

        when(restTemplate.getForObject(any(URI.class), eq(SpoonacularComplexSearchResponse.class)))
                .thenReturn(response);
        when(spoonacularRecipeMapper.toRecipe(recipe))
                .thenReturn(recipeResponse);

        // Act
        List<Recipe> result = spoonacularService.getRecipesByName(name, Taste.EMPTY, 20);

        // Assert
        assertEquals(1, result.size());
        String capturedUrl = searchedUrl();
        assertTrue(capturedUrl.contains("type=main%20course"));
        assertFalse(capturedUrl.contains("query="));
    }

    @Test
    void getPopularRecipes_ShouldSendTheWholeTaste() {
        // Arrange
        Taste taste = new Taste(
                List.of(Cuisine.ITALIAN, Cuisine.MIDDLE_EASTERN),
                Diet.VEGETARIAN,
                List.of(Intolerance.TREE_NUT, Intolerance.PEANUT),
                List.of("blue cheese", "olives"),
                true);
        when(restTemplate.getForObject(any(URI.class), eq(SpoonacularComplexSearchResponse.class)))
                .thenReturn(SpoonacularComplexSearchResponse.builder().results(List.of()).build());

        // Act
        spoonacularService.getPopularRecipes(taste, 15, 10);

        // Assert
        String url = searchedUrl();
        assertAll(
                () -> assertTrue(url.contains("sort=popularity")),
                () -> assertTrue(url.contains("offset=15")),
                () -> assertTrue(url.contains("number=10")),
                () -> assertTrue(url.contains("cuisine=italian%2Cmiddle%20eastern")),
                () -> assertTrue(url.contains("diet=vegetarian")),
                () -> assertTrue(url.contains("intolerances=tree%20nut%2Cpeanut")),
                () -> assertTrue(url.contains("excludeIngredients=blue%20cheese%2Colives%2Calmond%2Ccashew"), "tree nuts also by name")
        );
    }

    @Test
    void getRecipesByName_ShouldNotLetTheNameAddParameters() {
        // Arrange
        when(restTemplate.getForObject(any(URI.class), eq(SpoonacularComplexSearchResponse.class)))
                .thenReturn(SpoonacularComplexSearchResponse.builder().results(List.of()).build());

        // Act
        spoonacularService.getRecipesByName("mac&number=100 {x} +", Taste.EMPTY, 20);

        // Assert
        String url = searchedUrl();
        assertTrue(url.contains("query=mac%26number%3D100%20%7Bx%7D%20%2B"), url);
        assertFalse(url.contains("sort="));
    }

    private String searchedUrl() {
        ArgumentCaptor<URI> uriCaptor = ArgumentCaptor.forClass(URI.class);
        verify(restTemplate).getForObject(uriCaptor.capture(), eq(SpoonacularComplexSearchResponse.class));
        return uriCaptor.getValue().toString();
    }

    private static URI uriContaining(String part) {
        return argThat(uri -> uri != null && uri.toString().contains(part));
    }
}
