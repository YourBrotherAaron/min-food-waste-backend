//package net.barnowlstudio.food_waste_backend.business.impl;
//
//import net.barnowlstudio.food_waste_backend.dto.external.SpoonacularComplexSearchResponse;
//import net.barnowlstudio.food_waste_backend.dto.external.SpoonacularDetailedRecipeResponse;
//import net.barnowlstudio.food_waste_backend.dto.external.SpoonacularRecipeResponse;
//import net.barnowlstudio.food_waste_backend.dto.response.recipes.DetailedRecipeResponse;
//import net.barnowlstudio.food_waste_backend.dto.response.recipes.PagedRecipesResponse;
//import net.barnowlstudio.food_waste_backend.dto.response.recipes.RecipeResponse;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.test.util.ReflectionTestUtils;
//import org.springframework.web.client.RestTemplate;
//import org.springframework.web.server.ResponseStatusException;
//
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.when;
//import static org.springframework.http.HttpStatus.*;
//
//@ExtendWith(MockitoExtension.class)
//class SpoonacularServiceTest {
//    @Mock
//    private RestTemplate restTemplate;
//
//    @InjectMocks
//    private SpoonacularServiceImpl spoonacularService;
//
//    @BeforeEach
//    void setUp() {
//        spoonacularService = new SpoonacularServiceImpl(restTemplate);
//
//        ReflectionTestUtils.setField(spoonacularService, "apiKey", "test-api-key");
//        ReflectionTestUtils.setField(spoonacularService, "pageSize", 30);
//    }
//
////    @Test
////    void getRecipes_ShouldReturnPagedRecipes_WhenSpoonacularReturnsResults() {
////        // Arrange
////        SpoonacularRecipeResponse recipe = SpoonacularRecipeResponse.builder()
////                .id(1L)
////                .title("Spaghetti")
////                .build();
////
////        SpoonacularComplexSearchResponse response = SpoonacularComplexSearchResponse.builder()
////                .results(List.of(recipe))
////                .totalResults(40)
////                .build();
////
////        when(restTemplate.getForObject(anyString(), eq(SpoonacularComplexSearchResponse.class)))
////                .thenReturn(response);
////
////        // Act
////        PagedRecipesResponse result = spoonacularService.getRecipes(0);
////
////        // Assert
////        assertEquals(1, result.getRecipes().size());
////        assertEquals(0, result.getOffset());
////        assertEquals(40, result.getTotalResults());
////        assertEquals(30, result.getNextOffset());
////        assertTrue(result.isHasMore());
////    }
//
////    @Test
////    void getRecipes_hasMoreIsFalse_whenOnLastPage() {
////        // Arrange
////        SpoonacularComplexSearchResponse fakeResponse = SpoonacularComplexSearchResponse.builder()
////                .results(List.of(new SpoonacularRecipeResponse()))
////                .totalResults(10)
////                .build();
////
////        when(restTemplate.getForObject(anyString(), eq(SpoonacularComplexSearchResponse.class)))
////                .thenReturn(fakeResponse);
////
////        // Act
////        PagedRecipesResponse result = spoonacularService.getRecipes(0);
////
////        // Assert
////        assertFalse(result.isHasMore());
////    }
//
//    @Test
//    void getRecipes_throwsBadGateway_WhenSpoonacularResponseIsNull() {
//        // Arrange
//        when(restTemplate.getForObject(anyString(), eq(SpoonacularComplexSearchResponse.class)))
//                .thenReturn(null);
//
//        // Act
//        ResponseStatusException response = assertThrows(
//                ResponseStatusException.class,
//                () -> spoonacularService.getRecipes(0)
//        );
//
//        // Assert
//        assertEquals(BAD_GATEWAY, response.getStatusCode());
//    }
//
//    @Test
//    void getRecipes_ShouldThrowBadGateway_WhenResultsAreNull() {
//        // Arrange
//        SpoonacularComplexSearchResponse response = new SpoonacularComplexSearchResponse();
//        response.setResults(null);
//
//        when(restTemplate.getForObject(anyString(), eq(SpoonacularComplexSearchResponse.class)))
//                .thenReturn(response);
//
//        ResponseStatusException exception =  assertThrows(
//                ResponseStatusException.class,
//                () -> spoonacularService.getRecipes(0)
//        );
//
//        assertEquals(BAD_GATEWAY, exception.getStatusCode());
//    }
//
//    @Test
//    void getRecipeById_ShouldReturnRecipe_WhenRecipeExists() {
//        // Arrange
//        SpoonacularRecipeResponse response = new SpoonacularRecipeResponse();
//        response.setId(1L);
//        response.setTitle("Pasta");
//
//        when(restTemplate.getForObject(contains("/recipes/1/information"), eq(SpoonacularRecipeResponse.class)))
//                .thenReturn(response);
//
//        // Act
//        RecipeResponse result = spoonacularService.getRecipeById(1L);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1L, result.getId());
//        assertEquals("Pasta", result.getTitle());
//    }
//
//    @Test
//    void getRecipeById_ShouldThrowNotFound_WhenRecipeDoesNotExist() {
//        // Arrange
//        when(restTemplate.getForObject(anyString(), eq(SpoonacularRecipeResponse.class)))
//                .thenReturn(null);
//
//        // Act
//        ResponseStatusException exception = assertThrows(
//                ResponseStatusException.class,
//                () -> spoonacularService.getRecipeById(999L)
//        );
//
//        // Assert
//        assertEquals(NOT_FOUND, exception.getStatusCode());
//    }
//
//    @Test
//    void getBulkRecipesByIds_ShouldReturnRecipes_WhenRecipesExist() {
//        // Arrange
//        SpoonacularDetailedRecipeResponse recipe = new SpoonacularDetailedRecipeResponse();
//        recipe.setId(1L);
//        recipe.setTitle("Pasta");
//
//        SpoonacularDetailedRecipeResponse[] response = new SpoonacularDetailedRecipeResponse[] {
//                recipe
//        };
//
//        when(restTemplate.getForObject(contains("/recipes/informationBulk"), eq(SpoonacularDetailedRecipeResponse[].class)))
//                .thenReturn(response);
//
//        // Act
//        List<DetailedRecipeResponse> result = spoonacularService.getBulkRecipesByIds(List.of(1L));
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//        assertEquals(1L, result.get(0).getId());
//        assertEquals("Pasta", result.get(0).getTitle());
//    }
//
//    @Test
//    void getBulkRecipesByIds_ShouldThrowBadRequest_WhenRecipeIdsAreNull() {
//        // Act
//        ResponseStatusException exception = assertThrows(
//                ResponseStatusException.class,
//                () -> spoonacularService.getBulkRecipesByIds(null)
//        );
//
//        // Assert
//        assertEquals(BAD_REQUEST, exception.getStatusCode());
//    }
//
//    @Test
//    void getBulkRecipesByIds_ShouldThrowBadRequest_WhenRecipeIdsAreEmpty() {
//        // Arrange
//        List<Long> emptyRecipeIds = List.of();
//
//        // Act
//        ResponseStatusException exception = assertThrows(
//                ResponseStatusException.class,
//                () -> spoonacularService.getBulkRecipesByIds(emptyRecipeIds)
//        );
//
//        // Assert
//        assertEquals(BAD_REQUEST, exception.getStatusCode());
//    }
//
//    @Test
//    void getBulkRecipesByIds_ShouldThrowNotFound_WhenResponseIsNull() {
//        // Arrange
//        List<Long> emptyRecipeIds = List.of(1L);
//
//        when(restTemplate.getForObject(anyString(), eq(SpoonacularDetailedRecipeResponse[].class)))
//                .thenReturn(null);
//
//        // Act
//        ResponseStatusException exception = assertThrows(
//                ResponseStatusException.class,
//                () -> spoonacularService.getBulkRecipesByIds(emptyRecipeIds)
//        );
//
//        // Assert
//        assertEquals(NOT_FOUND, exception.getStatusCode());
//    }
//
//    @Test
//    void getBulkRecipesByIds_ShouldThrowNotFound_WhenResponseIsEmpty() {
//        // Arrange
//        List<Long> emptyRecipeIds = List.of(1L);
//
//        when(restTemplate.getForObject(anyString(), eq(SpoonacularDetailedRecipeResponse[].class)))
//                .thenReturn(new SpoonacularDetailedRecipeResponse[0]);
//
//        // Act
//        ResponseStatusException exception = assertThrows(
//                ResponseStatusException.class,
//                () -> spoonacularService.getBulkRecipesByIds(emptyRecipeIds)
//        );
//
//        // Assert
//        assertEquals(NOT_FOUND, exception.getStatusCode());
//    }
//}
