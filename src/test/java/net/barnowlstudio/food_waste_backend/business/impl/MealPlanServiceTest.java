package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.business.SpoonacularService;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.domain.MealPlan;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.persistence.MealPlanRepository;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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

    @InjectMocks
    private MealPlanServiceImpl mealPlanService;

    // --- GET USER MEAL PLANS ---

    @Test
    void getUserMealPlans_ShouldReturnListOfMealPlans_WhenUserExists() {
        // Arrange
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

        // Act
        List<MealPlan> result = mealPlanService.getUserMealPlans(email);

        // Assert
        assertEquals(mealPlans, result);

        verify(userRepository).findByEmail(email);
        verify(mealPlanRepository).getUserMealPlans(email);
        verifyNoInteractions(spoonacularService);
    }

    @Test
    void getUserMealPlans_ShouldThrowIllegalArgumentException_WhenEmailIsNull() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> mealPlanService.getUserMealPlans(null));

        verifyNoInteractions(userRepository, mealPlanRepository, spoonacularService);
    }

    @Test
    void getUserMealPlans_ShouldThrowIllegalArgumentException_WhenEmailIsBlank() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> mealPlanService.getUserMealPlans(""));

        verifyNoInteractions(userRepository, mealPlanRepository, spoonacularService);
    }

    @Test
    void getUserMealPlans_ShouldThrowIllegalArgumentException_WhenEmailIsWhitespace() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> mealPlanService.getUserMealPlans("   "));

        verifyNoInteractions(userRepository, mealPlanRepository, spoonacularService);
    }

    @Test
    void getUserMealPlans_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        // Arrange
        String email = "missing@example.com";

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(UserNotFoundException.class, () -> mealPlanService.getUserMealPlans(email));

        verify(userRepository).findByEmail(email);
        verifyNoInteractions(mealPlanRepository, spoonacularService);
    }

    // --- GET USER MEAL PLAN BY ID ---

    @Test
    void getUserMealPlanById_ShouldReturnMealPlan_WhenEmailAndIdAreValid() {
        // Arrange
        String email = "real@email.com";
        Long mealPlanId = 5L;
        MealPlan mealPlan = MealPlan.builder()
                .id(mealPlanId)
                .name("Week plan")
                .build();

        when(mealPlanRepository.findByIdAndUserEmail(mealPlanId, email)).thenReturn(mealPlan);

        // Act
        MealPlan result = mealPlanService.getUserMealPlanById(email, mealPlanId);

        // Assert
        assertEquals(mealPlan, result);

        verify(mealPlanRepository).findByIdAndUserEmail(mealPlanId, email);
        verifyNoInteractions(userRepository, spoonacularService);
    }

    @Test
    void getUserMealPlanById_ShouldThrowIllegalArgumentException_WhenEmailIsNull() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> mealPlanService.getUserMealPlanById(null, 1L));

        verifyNoInteractions(userRepository, mealPlanRepository, spoonacularService);
    }

    @Test
    void getUserMealPlanById_ShouldThrowIllegalArgumentException_WhenEmailIsBlank() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> mealPlanService.getUserMealPlanById("", 1L));

        verifyNoInteractions(userRepository, mealPlanRepository, spoonacularService);
    }

    @Test
    void getUserMealPlanById_ShouldThrowIllegalArgumentException_WhenMealPlanIdIsNull() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> mealPlanService.getUserMealPlanById("real@email.com", null));

        verifyNoInteractions(userRepository, mealPlanRepository, spoonacularService);
    }

    @Test
    void getUserMealPlanById_ShouldThrowIllegalArgumentException_WhenMealPlanIdIsLessThanOne() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> mealPlanService.getUserMealPlanById("real@email.com", 0L));

        verifyNoInteractions(userRepository, mealPlanRepository, spoonacularService);
    }

    // --- ADD MEAL PLAN TO USER ---

    @Test
    void addMealPlanToUser_ShouldSaveMealPlan_WhenUserExists() {
        // Arrange
        String email = "test@email.com";
        String mealPlanName = "Week 55";
        List<Long> externalRecipeIds = List.of(100L, 200L);

        User user = User.builder()
                .id(1L)
                .email(email)
                .name("Test User")
                .build();

        List<DetailedRecipe> recipes = List.of(
                DetailedRecipe.builder().externalId(100L).title("Pasta").build(),
                DetailedRecipe.builder().externalId(200L).title("Soup").build()
        );

        MealPlan savedMealPlan = MealPlan.builder()
                .id(10L)
                .name(mealPlanName)
                .meals(recipes)
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(spoonacularService.getBulkRecipesByIds(externalRecipeIds)).thenReturn(recipes);
        when(mealPlanRepository.addMealPlanToUser(eq(email), any(MealPlan.class))).thenReturn(savedMealPlan);

        // Act
        MealPlan response = mealPlanService.addMealPlanToUser(email, mealPlanName, externalRecipeIds);

        // Assert
        assertEquals(savedMealPlan, response);

        verify(userRepository).findByEmail(email);
        verify(spoonacularService).getBulkRecipesByIds(externalRecipeIds);

        ArgumentCaptor<MealPlan> mealPlanCaptor = ArgumentCaptor.forClass(MealPlan.class);
        verify(mealPlanRepository).addMealPlanToUser(eq(email), mealPlanCaptor.capture());

        MealPlan capturedMealPlan = mealPlanCaptor.getValue();
        assertNull(capturedMealPlan.getId());
        assertEquals(mealPlanName, capturedMealPlan.getName());
        assertEquals(recipes, capturedMealPlan.getMeals());
        assertNotNull(capturedMealPlan.getCreatedAt());
    }

    @Test
    void addMealPlanToUser_ShouldThrowIllegalArgumentException_WhenEmailIsNull() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> mealPlanService.addMealPlanToUser(null, "My meal plan", List.of(1L)));

        verifyNoInteractions(userRepository, mealPlanRepository, spoonacularService);
    }

    @Test
    void addMealPlanToUser_ShouldThrowIllegalArgumentException_WhenEmailIsBlank() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> mealPlanService.addMealPlanToUser("", "My meal plan", List.of(1L)));

        verifyNoInteractions(userRepository, mealPlanRepository, spoonacularService);
    }

    @Test
    void addMealPlanToUser_ShouldThrowIllegalArgumentException_WhenEmailIsWhitespace() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> mealPlanService.addMealPlanToUser("   ", "My meal plan", List.of(1L)));

        verifyNoInteractions(userRepository, mealPlanRepository, spoonacularService);
    }

    @Test
    void addMealPlanToUser_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        // Arrange
        String email = "missing@example.com";

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(UserNotFoundException.class,
                () -> mealPlanService.addMealPlanToUser(email, "My meal plan", List.of(1L)));

        verify(userRepository).findByEmail(email);
        verifyNoInteractions(mealPlanRepository, spoonacularService);
    }
}
