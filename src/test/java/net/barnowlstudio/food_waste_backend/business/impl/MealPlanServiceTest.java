package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.business.SpoonacularService;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.domain.MealPlan;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.persistence.MealPlanRepository;
import net.barnowlstudio.food_waste_backend.persistence.RecipeRepository;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MealPlanServiceTest {

    @Mock
    private SpoonacularService spoonacularService;

    @Mock
    private MealPlanRepository mealPlanRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RecipeRepository recipeRepository; // add this

    @InjectMocks
    private MealPlanServiceImpl mealPlanService;

    // --- GET USER MEAL PLANS ---

    @Test
    void getUserMealPlans_ShouldReturnListOfMealPlans_WhenUserExists() {
        String email = "real@email.com";

        User user = User.builder()
                .id(1L)
                .email(email)
                .name("Real")
                .build();

        List<MealPlan> mealPlans = List.of(
                MealPlan.builder().id(1L).name("Week 43").build(),
                MealPlan.builder().id(2L).name("Week 46").build()
        );

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(mealPlanRepository.getUserMealPlans(email)).thenReturn(mealPlans);

        List<MealPlan> result = mealPlanService.getUserMealPlans(email);

        assertEquals(mealPlans, result);
        verify(userRepository).findByEmail(email);
        verify(mealPlanRepository).getUserMealPlans(email);
        verifyNoInteractions(spoonacularService);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void getUserMealPlans_ShouldThrowIllegalArgumentException_WhenEmailIsInvalid(String email) {
        assertThrows(
                IllegalArgumentException.class,
                () -> mealPlanService.getUserMealPlans(email)
        );

        verifyNoInteractions(userRepository, mealPlanRepository, spoonacularService);
    }

    @Test
    void getUserMealPlans_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        String email = "missing@example.com";

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> mealPlanService.getUserMealPlans(email));

        verify(userRepository).findByEmail(email);
        verifyNoInteractions(mealPlanRepository, spoonacularService);
    }

    // --- GET USER MEAL PLAN BY ID ---

    @Test
    void getUserMealPlanById_ShouldReturnMealPlan_WhenEmailAndIdAreValid() {
        String email = "real@email.com";
        Long mealPlanId = 5L;

        MealPlan retrieved = MealPlan.builder()
                .id(mealPlanId)
                .name("Week plan")
                .createdAt(LocalDateTime.now())
                .meals(List.of())
                .build();

        when(mealPlanRepository.findByIdAndUserEmail(mealPlanId, email)).thenReturn(retrieved);
        when(mealPlanRepository.save(eq(email), any(MealPlan.class))).thenReturn(retrieved);

        MealPlan result = mealPlanService.getUserMealPlanById(email, mealPlanId);

        assertEquals(retrieved, result);

        verify(mealPlanRepository).findByIdAndUserEmail(mealPlanId, email);
        verify(mealPlanRepository).save(eq(email), any(MealPlan.class));
        verifyNoInteractions(userRepository, spoonacularService);
    }

    @Test
    void getUserMealPlanById_ShouldUpdateLastOpened_WhenCalled() {
        String email = "real@email.com";
        Long mealPlanId = 5L;
        LocalDateTime before = LocalDateTime.now().minusDays(1);

        MealPlan retrieved = MealPlan.builder()
                .id(mealPlanId)
                .name("Week plan")
                .lastOpened(before)
                .createdAt(before)
                .meals(List.of())
                .build();

        when(mealPlanRepository.findByIdAndUserEmail(mealPlanId, email)).thenReturn(retrieved);
        when(mealPlanRepository.save(eq(email), any(MealPlan.class))).thenReturn(retrieved);

        mealPlanService.getUserMealPlanById(email, mealPlanId);

        ArgumentCaptor<MealPlan> captor = ArgumentCaptor.forClass(MealPlan.class);
        verify(mealPlanRepository).save(eq(email), captor.capture());

        assertTrue(captor.getValue().getLastOpened().isAfter(before));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void getUserMealPlanById_ShouldThrowIllegalArgumentException_WhenEmailIsInvalid(String email) {
        assertThrows(
                IllegalArgumentException.class,
                () -> mealPlanService.getUserMealPlanById(email, 1L)
        );

        verifyNoInteractions(userRepository, mealPlanRepository, spoonacularService);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -1})
    void getUserMealPlanById_ShouldThrowIllegalArgumentException_WhenMealPlanIdIsInvalid(Long mealPlanId) {
        assertThrows(
                IllegalArgumentException.class,
                () -> mealPlanService.getUserMealPlanById("real@email.com", mealPlanId)
        );

        verifyNoInteractions(userRepository, mealPlanRepository, spoonacularService);
    }

    // --- ADD MEAL PLAN TO USER ---

    @Test
    void addMealPlanToUser_ShouldSaveMealPlan_WhenInputIsValid() {
        String email = "test@email.com";
        String mealPlanName = "Week 55";
        List<Long> externalRecipeIds = List.of(100L, 200L);

        List<DetailedRecipe> recipes = List.of(
                DetailedRecipe.builder().externalId(100L).title("Pasta").build(),
                DetailedRecipe.builder().externalId(200L).title("Soup").build()
        );

        MealPlan savedMealPlan = MealPlan.builder()
                .id(10L)
                .name(mealPlanName)
                .meals(recipes)
                .build();

        when(spoonacularService.getBulkRecipesByIds(externalRecipeIds)).thenReturn(recipes);
        when(mealPlanRepository.addMealPlanToUser(eq(email), any(MealPlan.class))).thenReturn(savedMealPlan);

        MealPlan response = mealPlanService.addMealPlanToUser(email, mealPlanName, externalRecipeIds);

        assertEquals(savedMealPlan, response);

        verify(spoonacularService).getBulkRecipesByIds(externalRecipeIds);

        ArgumentCaptor<MealPlan> captor = ArgumentCaptor.forClass(MealPlan.class);
        verify(mealPlanRepository).addMealPlanToUser(eq(email), captor.capture());

        MealPlan captured = captor.getValue();
        assertNull(captured.getId());
        assertEquals(mealPlanName, captured.getName());
        assertEquals(recipes, captured.getMeals());
        assertNotNull(captured.getCreatedAt());
        assertNotNull(captured.getLastOpened());

        verifyNoInteractions(userRepository);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void addMealPlanToUser_ShouldThrowIllegalArgumentException_WhenEmailIsInvalid(String email) {
        // Arrange
        List<Long> externalRecipeIds = List.of(1L);

        assertThrows(
                IllegalArgumentException.class,
                () -> mealPlanService.addMealPlanToUser(email, "My meal plan", externalRecipeIds)
        );

        verifyNoInteractions(userRepository, mealPlanRepository, spoonacularService);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void addMealPlanToUser_ShouldThrowIllegalArgumentException_WhenMealPlanNameIsInvalid(String name) {
        // Arrange
        List<Long> externalRecipeIds = List.of(1L);

        assertThrows(
                IllegalArgumentException.class,
                () -> mealPlanService.addMealPlanToUser("test@email.com", name, externalRecipeIds)
        );

        verifyNoInteractions(userRepository, mealPlanRepository, spoonacularService);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void addMealPlanToUser_ShouldThrowIllegalArgumentException_WhenRecipeIdsAreEmpty(List<Long> externalRecipeIds) {
        assertThrows(
                IllegalArgumentException.class,
                () -> mealPlanService.addMealPlanToUser("test@email.com", "My meal plan", externalRecipeIds)
        );

        verifyNoInteractions(userRepository, mealPlanRepository, spoonacularService);
    }

    @Test
    void addMealPlanToUser_ShouldUseCachedRecipes_WhenAllRecipesExistLocally() {
        String email = "test@email.com";
        List<Long> ids = List.of(100L, 200L);

        DetailedRecipe r1 = DetailedRecipe.builder().externalId(100L).title("Pasta").build();
        DetailedRecipe r2 = DetailedRecipe.builder().externalId(200L).title("Soup").build();

        MealPlan saved = MealPlan.builder().id(10L).name("Week 55").meals(List.of(r1, r2)).build();

        when(recipeRepository.findByExternalRecipeId(100L)).thenReturn(r1);
        when(recipeRepository.findByExternalRecipeId(200L)).thenReturn(r2);
        when(mealPlanRepository.addMealPlanToUser(eq(email), any())).thenReturn(saved);

        mealPlanService.addMealPlanToUser(email, "Week 55", ids);

        verify(recipeRepository).findByExternalRecipeId(100L);
        verify(recipeRepository).findByExternalRecipeId(200L);
        verifyNoInteractions(spoonacularService); // key assertion
    }

    @Test
    void addMealPlanToUser_ShouldFetchFromSpoonacular_WhenNoRecipesCached() {
        String email = "test@email.com";
        List<Long> ids = List.of(100L, 200L);

        DetailedRecipe r1 = DetailedRecipe.builder().externalId(100L).title("Pasta").build();
        DetailedRecipe r2 = DetailedRecipe.builder().externalId(200L).title("Soup").build();

        MealPlan saved = MealPlan.builder().id(10L).name("Week 55").meals(List.of(r1, r2)).build();

        when(recipeRepository.findByExternalRecipeId(any())).thenReturn(null);
        when(spoonacularService.getBulkRecipesByIds(ids)).thenReturn(List.of(r1, r2));
        when(mealPlanRepository.addMealPlanToUser(eq(email), any())).thenReturn(saved);

        mealPlanService.addMealPlanToUser(email, "Week 55", ids);

        verify(spoonacularService).getBulkRecipesByIds(ids); // Spoonacular was called
    }

    @Test
    void addMealPlanToUser_ShouldOnlyFetchMissingRecipes_WhenSomeAreCached() {
        String email = "test@email.com";
        List<Long> ids = List.of(100L, 200L);

        DetailedRecipe r1 = DetailedRecipe.builder().externalId(100L).title("Pasta").build();
        DetailedRecipe r2 = DetailedRecipe.builder().externalId(200L).title("Soup").build();

        MealPlan saved = MealPlan.builder().id(10L).name("Week 55").meals(List.of(r1, r2)).build();

        when(recipeRepository.findByExternalRecipeId(100L)).thenReturn(r1);  // cached
        when(recipeRepository.findByExternalRecipeId(200L)).thenReturn(null); // missing
        when(spoonacularService.getBulkRecipesByIds(List.of(200L))).thenReturn(List.of(r2));
        when(mealPlanRepository.addMealPlanToUser(eq(email), any())).thenReturn(saved);

        mealPlanService.addMealPlanToUser(email, "Week 55", ids);

        verify(spoonacularService).getBulkRecipesByIds(List.of(200L)); // only missing ID
    }

    // --- Update Meal Plan ---

    @Test
    void UpdateMealPlan_ShouldReturnUpdatedMealPlan_WhenValid() {
        // Arrange
        String email = "test@email.com";
        Long mealPlanId = 1L;
        String newPlanName = "Changed name";

        MealPlan original = MealPlan.builder()
                .id(mealPlanId)
                .name("Original name")
                .lastOpened(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .meals(List.of())
                .build();

        MealPlan updatedMealPlan = MealPlan.builder()
                .id(mealPlanId)
                .name(newPlanName)
                .lastOpened(original.getLastOpened())
                .createdAt(original.getCreatedAt())
                .meals(original.getMeals())
                .build();

        when(mealPlanRepository.findByIdAndUserEmail(mealPlanId, email))
                .thenReturn(original);


        // Act
        mealPlanService.updateMealPlan(email, mealPlanId, newPlanName);

        // Assert
        verify(mealPlanRepository).save(email, updatedMealPlan);
    }

    @Test
    void updateMealPlan_ShouldNotSave_WhenNameIsUnchanged() {
        String email = "test@email.com";
        Long mealPlanId = 1L;

        MealPlan original = MealPlan.builder()
                .id(mealPlanId)
                .name("Same name")
                .lastOpened(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .meals(List.of())
                .build();

        when(mealPlanRepository.findByIdAndUserEmail(mealPlanId, email)).thenReturn(original);

        mealPlanService.updateMealPlan(email, mealPlanId, "Same name");

        verify(mealPlanRepository, never()).save(any(), any());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void updateMealPlan_ShouldThrowIllegalArgumentException_WhenEmailIsInvalid(String email) {
        assertThrows(
                IllegalArgumentException.class,
                () -> mealPlanService.updateMealPlan(email, 1L, "New name")
        );

        verifyNoInteractions(mealPlanRepository, spoonacularService);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -1})
    void updateMealPlan_ShouldThrowIllegalArgumentException_WhenMealPlanIdIsInvalid(Long mealPlanId) {
        assertThrows(
                IllegalArgumentException.class,
                () -> mealPlanService.updateMealPlan("test@email.com", mealPlanId, "New name")
        );

        verifyNoInteractions(mealPlanRepository, spoonacularService);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void updateMealPlan_ShouldThrowIllegalArgumentException_WhenNewNameIsInvalid(String newName) {
        assertThrows(
                IllegalArgumentException.class,
                () -> mealPlanService.updateMealPlan("test@email.com", 1L, newName)
        );

        verifyNoInteractions(mealPlanRepository, spoonacularService);
    }
}