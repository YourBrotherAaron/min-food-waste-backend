package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MealPlanServiceTest {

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
                .email("real@email.com")
                .name("Real")
                .build();

        List<MealPlan> mealPlans = List.of(
            MealPlan.builder().name("Week 43").build(),
            MealPlan.builder().name("Week 46").build()
        );

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(mealPlanRepository.getUserMealPlans(email)).thenReturn(mealPlans);

        // Act
        List<MealPlan> result = mealPlanService.getUserMealPlans(email);

        // Assert
        assertEquals(2, result.size());
        assertEquals(mealPlans, result);

        verify(userRepository).findByEmail(email);
        verify(mealPlanRepository).getUserMealPlans(email);
    }

    @Test
    void getUserMealPlans_ShouldThrowIllegalArgumentException_WhenEmailIsBlank(){
        // Arrange
        String email = "";

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> mealPlanService.getUserMealPlans(email));

        verify(userRepository, never()).findByEmail(email);
        verify(mealPlanRepository, never()).getUserMealPlans(email);
    }

    @Test
    void getUserMealPlans_ShouldThrowIllegalArgumentException_WhenEmailIsWhitespace(){
        // Arrange
        String email = "   ";

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> mealPlanService.getUserMealPlans(email));

        verify(userRepository, never()).findByEmail(email);
        verify(mealPlanRepository, never()).getUserMealPlans(email);
    }

    @Test
    void getUserMealPlans_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        // Arrange
        String email = "missing@example.com";

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(UserNotFoundException.class, () -> mealPlanService.getUserMealPlans(email));

        verify(userRepository).findByEmail(email);
        verify(mealPlanRepository, never()).getUserMealPlans(anyString());
    }

    // --- ADD MEAL PLAN TO USER ---

    @Test
    void addMealPlanToUser_ShouldSaveMealPlan_WhenUserExists() {
        // Arrange
        String email = "test@email.com";

        User user = User.builder()
                .id(1L)
                .email(email)
                .name("Test User")
                .build();

        MealPlan request = MealPlan.builder()
                .name("Week 55")
                .meals(List.of())
                .build();

        MealPlan savedMealPlan = MealPlan.builder()
                .id(10L)
                .name("Week 55")
                .createdAt(LocalDateTime.now())
                .meals(List.of())
                .user(user)
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(mealPlanRepository.addMealPlanToUser(eq(email), any(MealPlan.class)))
                .thenReturn(savedMealPlan);

        // Act
        MealPlan response = mealPlanService.addMealPlanToUser(email, request);

        // Assert
        assertEquals(10L, response.getId());
        assertEquals("Week 55", response.getName());

        verify(userRepository).findByEmail(email);

        ArgumentCaptor<MealPlan> mealPlanCaptor = ArgumentCaptor.forClass(MealPlan.class);
        verify(mealPlanRepository).addMealPlanToUser(eq(email), mealPlanCaptor.capture());

        MealPlan capturedMealPlan = mealPlanCaptor.getValue();

        assertEquals("Week 55", capturedMealPlan.getName());
        assertEquals(request.getMeals(), capturedMealPlan.getMeals());
        assertNotNull(capturedMealPlan.getCreatedAt());
    }

    @Test
    void addMealPlanToUser_ShouldThrowIllegalArgumentException_WhenEmailIsBlank() {
        // Arrange
        String email = "";
        MealPlan request = MealPlan.builder()
                .name("My meal plan")
                .build();

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> mealPlanService.addMealPlanToUser(email, request));

        verify(userRepository, never()).findByEmail(anyString());
        verify(mealPlanRepository, never()).addMealPlanToUser(anyString(), any(MealPlan.class));
    }

    @Test
    void addMealPlanToUser_ShouldThrowIllegalArgumentException_WhenEmailIsWhitespace() {
        // Arrange
        String email = "   ";
        MealPlan request = MealPlan.builder()
                .name("My meal plan")
                .build();

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> mealPlanService.addMealPlanToUser(email, request));

        verify(userRepository, never()).findByEmail(anyString());
        verify(mealPlanRepository, never()).addMealPlanToUser(anyString(), any(MealPlan.class));
    }

    @Test
    void addMealPlanToUser_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        // Arrange
        String email = "missing@example.com";

        MealPlan request = MealPlan.builder()
                .name("My meal plan")
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(UserNotFoundException.class, () -> mealPlanService.addMealPlanToUser(email, request));

        verify(userRepository).findByEmail(email);
        verify(mealPlanRepository, never()).addMealPlanToUser(anyString(), any(MealPlan.class));
    }
}
