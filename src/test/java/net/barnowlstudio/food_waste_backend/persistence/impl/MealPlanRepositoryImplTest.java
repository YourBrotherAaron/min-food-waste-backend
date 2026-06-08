package net.barnowlstudio.food_waste_backend.persistence.impl;

import net.barnowlstudio.food_waste_backend.AbstractIntegrationTest;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.domain.MealPlan;
import net.barnowlstudio.food_waste_backend.persistence.MealPlanRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.MealPlanDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.RecipeDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.UserDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.entity.DetailedRecipeEntity;
import net.barnowlstudio.food_waste_backend.persistence.entity.MealPlanEntity;
import net.barnowlstudio.food_waste_backend.persistence.entity.UserEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class MealPlanRepositoryImplTest extends AbstractIntegrationTest {

    @Autowired
    private MealPlanRepository mealPlanRepository;

    @Autowired
    private UserDBRepository userDBRepository;

    @Autowired
    private MealPlanDBRepository mealPlanDBRepository;

    @Autowired
    private RecipeDBRepository recipeDBRepository;

    // --- GET USER MEAL PLANS ---

    @Test
    void getUserMealPlans_ShouldReturnListOfMealPlans_WhenUserHasMealPlans() {
        UserEntity user = userDBRepository.save(UserEntity.builder()
                .email("test@email.com")
                .name("Test User")
                .password("hashedpassword")
                .build());

        mealPlanDBRepository.save(MealPlanEntity.builder()
                .name("Week 1")
                .lastOpened(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .user(user)
                .build());

        List<MealPlan> result = mealPlanRepository.getUserMealPlans("test@email.com");

        assertEquals(1, result.size());
        assertEquals("Week 1", result.getFirst().getName());
    }

    @Test
    void getUserMealPlans_ShouldReturnEmptyList_WhenUserHasNoMealPlans() {
        userDBRepository.save(UserEntity.builder()
                .email("test@email.com")
                .name("Test User")
                .password("hashedpassword")
                .build());

        List<MealPlan> result = mealPlanRepository.getUserMealPlans("test@email.com");

        assertEquals(0, result.size());
    }

    // --- FIND BY ID AND USER EMAIL ---

    @Test
    void findByIdAndUserEmail_ShouldReturnMealPlan_WithAllFields_WhenMealPlanExists() {
        UserEntity user = userDBRepository.save(UserEntity.builder()
                .email("test@email.com")
                .name("Test User")
                .password("hashedpassword")
                .build());

        MealPlanEntity saved = mealPlanDBRepository.save(MealPlanEntity.builder()
                .name("Week 1")
                .lastOpened(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .user(user)
                .build());

        MealPlan result = mealPlanRepository.findByIdAndUserEmail(saved.getId(), "test@email.com");

        assertNotNull(result);
        assertEquals(saved.getId(), result.getId());
        assertEquals("Week 1", result.getName());
    }

    @Test
    void findByIdAndUserEmail_ShouldThrowNotFound_WhenMealPlanDoesNotExist() {
        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> mealPlanRepository.findByIdAndUserEmail(999L, "test@email.com"));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void findByIdAndUserEmail_ShouldThrowNotFound_WhenMealPlanBelongsToAnotherUser() {
        UserEntity owner = userDBRepository.save(UserEntity.builder()
                .email("owner@email.com")
                .name("Owner")
                .password("hashedpassword")
                .build());

        MealPlanEntity saved = mealPlanDBRepository.save(MealPlanEntity.builder()
                .name("Week 1")
                .lastOpened(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .user(owner)
                .build());

        Long savedId = saved.getId();

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> mealPlanRepository.findByIdAndUserEmail(savedId, "other@email.com"));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    // --- SAVE (UPDATE) ---

    @Test
    void save_ShouldUpdateNameAndLastOpened_WhenMealPlanExists() {
        UserEntity user = userDBRepository.save(UserEntity.builder()
                .email("test@email.com")
                .name("Test User")
                .password("hashedpassword")
                .build());

        MealPlanEntity existing = mealPlanDBRepository.save(MealPlanEntity.builder()
                .name("Original Name")
                .lastOpened(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .user(user)
                .build());

        LocalDateTime newLastOpened = LocalDateTime.now().plusDays(1);
        MealPlan update = MealPlan.builder()
                .id(existing.getId())
                .name("Updated Name")
                .lastOpened(newLastOpened)
                .build();

        MealPlan result = mealPlanRepository.save("test@email.com", update);

        assertEquals(existing.getId(), result.getId());
        assertEquals("Updated Name", result.getName());
        assertEquals(newLastOpened, result.getLastOpened());
    }

    @Test
    void save_ShouldThrowResponseStatusException_WhenMealPlanDoesNotExist() {
        MealPlan update = MealPlan.builder()
                .id(999L)
                .name("Name")
                .lastOpened(LocalDateTime.now())
                .build();

        assertThrows(ResponseStatusException.class,
                () -> mealPlanRepository.save("test@email.com", update));
    }

    @Test
    void save_ShouldThrowResponseStatusException_WhenMealPlanBelongsToAnotherUser() {
        UserEntity owner = userDBRepository.save(UserEntity.builder()
                .email("owner@email.com")
                .name("Owner")
                .password("hashedpassword")
                .build());

        MealPlanEntity existing = mealPlanDBRepository.save(MealPlanEntity.builder()
                .name("Original Name")
                .lastOpened(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .user(owner)
                .build());

        MealPlan update = MealPlan.builder()
                .id(existing.getId())
                .name("Hacked Name")
                .lastOpened(LocalDateTime.now())
                .build();

        assertThrows(ResponseStatusException.class,
                () -> mealPlanRepository.save("other@email.com", update));
    }

    // --- ADD MEAL PLAN TO USER ---

    @Test
    void addMealPlanToUser_ShouldPersistMealPlan_WithNoRecipes_WhenUserExists() {
        userDBRepository.save(UserEntity.builder()
                .email("test@email.com")
                .name("Test User")
                .password("hashedpassword")
                .build());

        MealPlan request = MealPlan.builder()
                .name("Week 1")
                .lastOpened(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .meals(List.of())
                .build();

        MealPlan result = mealPlanRepository.addMealPlanToUser("test@email.com", request);

        assertNotNull(result.getId());
        assertEquals("Week 1", result.getName());
        assertEquals(0, result.getMeals().size());
        assertEquals(1, mealPlanDBRepository.count());
    }

    @Test
    void addMealPlanToUser_ShouldPersistMealPlan_WithRecipes_WhenUserExists() {
        userDBRepository.save(UserEntity.builder()
                .email("test@email.com")
                .name("Test User")
                .password("hashedpassword")
                .build());

        MealPlan request = MealPlan.builder()
                .name("Week 1")
                .lastOpened(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .meals(List.of(
                        DetailedRecipe.builder()
                                .externalId(1L)
                                .title("pasta")
                                .ingredients(List.of())
                                .instructions(List.of())
                                .build()
                ))
                .build();

        MealPlan result = mealPlanRepository.addMealPlanToUser("test@email.com", request);

        assertNotNull(result.getId());
        assertEquals("Week 1", result.getName());
        assertEquals(1, result.getMeals().size());
        assertEquals("pasta", result.getMeals().getFirst().getTitle());
    }

    @Test
    void addMealPlanToUser_ShouldReuseExistingRecipeEntity_WhenRecipeAlreadyExistsInDatabase() {
        userDBRepository.save(UserEntity.builder()
                .email("test@email.com")
                .name("Test User")
                .password("hashedpassword")
                .build());

        recipeDBRepository.save(DetailedRecipeEntity.builder()
                .externalRecipeId(1L)
                .title("pasta")
                .build());

        MealPlan request = MealPlan.builder()
                .name("Week 1")
                .lastOpened(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .meals(List.of(
                        DetailedRecipe.builder()
                                .externalId(1L)
                                .title("pasta")
                                .ingredients(List.of())
                                .instructions(List.of())
                                .build()
                ))
                .build();

        mealPlanRepository.addMealPlanToUser("test@email.com", request);

        assertEquals(1, recipeDBRepository.count());
    }

    @Test
    void addMealPlanToUser_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        MealPlan request = MealPlan.builder()
                .name("Week 1")
                .lastOpened(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .meals(List.of())
                .build();

        assertThrows(UserNotFoundException.class,
                () -> mealPlanRepository.addMealPlanToUser("nonexistent@email.com", request));

        assertEquals(0, mealPlanDBRepository.count());
    }
}
