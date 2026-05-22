package net.barnowlstudio.food_waste_backend.persistence.impl;

import net.barnowlstudio.food_waste_backend.AbstractIntegrationTest;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.persistence.FavoriteRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.FavoriteRecipeDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.RecipeDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.UserDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.entity.DetailedRecipeEntity;
import net.barnowlstudio.food_waste_backend.persistence.entity.UserEntity;
import net.barnowlstudio.food_waste_backend.persistence.entity.UserFavoriteRecipeEntity;
import net.barnowlstudio.food_waste_backend.persistence.util.RecipeEntityResolver;
import org.assertj.core.condition.AnyOf;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@SpringBootTest
@Transactional
public class FavoriteRepositoryImplTest extends AbstractIntegrationTest {

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private UserDBRepository userDBRepository;

    @Autowired
    private RecipeDBRepository recipeDBRepository;

    @Autowired
    private FavoriteRecipeDBRepository favoriteRecipeDBRepository;

    @Autowired
    private RecipeEntityResolver recipeEntityResolver;

    @Test
    void getFavorites_ShouldReturnListOfRecipes_WhenUserHasFavorites() {
        UserEntity user = userDBRepository.save(UserEntity.builder()
                .email("test@email.com")
                .name("Test User")
                .password("hashedpassword")
                .build());

        DetailedRecipeEntity recipe = recipeDBRepository.save(DetailedRecipeEntity.builder()
                .externalRecipeId(1L)
                .title("pasta")
                .build());

        favoriteRecipeDBRepository.save(UserFavoriteRecipeEntity.builder()
                .user(user)
                .recipe(recipe)
                .favoritedAt(LocalDateTime.now())
                .build());

        List<DetailedRecipe> result = favoriteRepository.getFavorites("test@email.com");

        assertEquals(1, result.size());
        assertEquals("pasta", result.getFirst().getTitle());
    }

    @Test
    void getFavorites_ShouldReturnEmptyList_WhenUserHasNoFavorites() {
        userDBRepository.save(UserEntity.builder()
                .email("test@email.com")
                .name("Test User")
                .password("hashedpassword")
                .build());

        List<DetailedRecipe> result = favoriteRepository.getFavorites("test@email.com");

        assertEquals(0, result.size());
    }

    @Test
    void isFavorited_ShouldReturnTrue_WhenRecipeIsFavorited() {
        UserEntity user = userDBRepository.save(UserEntity.builder()
                .email("test@email.com")
                .name("Test User")
                .password("hashedpassword")
                .build());

        DetailedRecipeEntity recipe = recipeDBRepository.save(DetailedRecipeEntity.builder()
                .externalRecipeId(1L)
                .title("pasta")
                .build());

        favoriteRecipeDBRepository.save(UserFavoriteRecipeEntity.builder()
                .user(user)
                .recipe(recipe)
                .favoritedAt(LocalDateTime.now())
                .build());

        boolean isFavorited = favoriteRepository.isFavorited(user.getEmail(), recipe.getExternalRecipeId());

        assertTrue(isFavorited);
    }

    @Test
    void isFavorited_ShouldReturnFalse_WhenRecipeIsNotFavorited() {
        UserEntity user = userDBRepository.save(UserEntity.builder()
                .email("test@email.com")
                .name("Test User")
                .password("hashedpassword")
                .build());

        DetailedRecipeEntity recipe = recipeDBRepository.save(DetailedRecipeEntity.builder()
                .externalRecipeId(1L)
                .title("pasta")
                .build());

        boolean isFavorited = favoriteRepository.isFavorited(user.getEmail(), recipe.getExternalRecipeId());

        assertFalse(isFavorited);
    }

    @Test
    void addFavorite_ShouldPersistFavorite_AndReturnRecipe() {
        UserEntity user = userDBRepository.save(UserEntity.builder()
                .email("test@email.com")
                .name("Test User")
                .password("hashedpassword")
                .build());

        DetailedRecipe recipe = DetailedRecipe.builder()
                .externalId(1L)
                .title("pasta")
                .ingredients(List.of())
                .instructions(List.of())
                .build();

        DetailedRecipe response = favoriteRepository.addFavorite(user.getEmail(), recipe);

        assertNotNull(response);
        assertEquals(1L, response.getExternalId());
        assertEquals("pasta", response.getTitle());
    }

    @Test
    void addFavorite_ShouldReuseExistingRecipeEntity_WhenRecipeAlreadyExistsInDatabase() {
        // Arrange
        UserEntity user = userDBRepository.save(UserEntity.builder()
                .email("test@email.com")
                .name("Test User")
                .password("hashedpassword")
                .build());

        DetailedRecipe recipe = DetailedRecipe.builder()
                .externalId(1L)
                .title("pasta")
                .ingredients(List.of())
                .instructions(List.of())
                .build();

        DetailedRecipeEntity savedRecipe = DetailedRecipeEntity.builder()
                .externalRecipeId(1L)
                .title("pasta")
                .ingredients(List.of())
                .instructions(List.of())
                .build();

        recipeDBRepository.save(savedRecipe);

        // Act
        DetailedRecipe response = favoriteRepository.addFavorite(user.getEmail(), recipe);

        // Assert
        assertNotNull(response);
        assertEquals(savedRecipe.getExternalRecipeId(), response.getExternalId());
        assertEquals(savedRecipe.getTitle(), response.getTitle());
        assertEquals(1L, recipeDBRepository.count());
    }

    @Test
    void addFavorite_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        String email = "nonexistent@email.com";

        DetailedRecipe recipe = DetailedRecipe.builder()
                .externalId(1L)
                .title("pasta")
                .ingredients(List.of())
                .instructions(List.of())
                .build();

        assertThrows(UserNotFoundException.class, () -> {
            favoriteRepository.addFavorite(email, recipe);
        });

        assertEquals(0, recipeDBRepository.count());
        assertEquals(0, favoriteRecipeDBRepository.count());
    }

    @Test
    void removeFavorite_ShouldDeleteFavorite_WhenFavoriteExists() {
        // Arrange
        UserEntity user = userDBRepository.save(UserEntity.builder()
                .email("test@email.com")
                .name("Test User")
                .password("hashedpassword")
                .build());

        DetailedRecipeEntity recipe = recipeDBRepository.save(DetailedRecipeEntity.builder()
                .externalRecipeId(1L)
                .title("pasta")
                .build());

        favoriteRecipeDBRepository.save(UserFavoriteRecipeEntity.builder()
                .user(user)
                .recipe(recipe)
                .favoritedAt(LocalDateTime.now())
                .build());

        long countBefore = favoriteRecipeDBRepository.count();

        // Act
        favoriteRepository.removeFavorite("test@email.com", 1L);

        // Assert
        assertEquals(1, countBefore);
        assertEquals(0, favoriteRecipeDBRepository.count());
    }
    
    @Test
    void removeFavorite_ShouldDoNothing_WhenFavoriteDoesNotExist() {
        // Act
        favoriteRepository.removeFavorite("nonexistent@email.com", 999L);

        // Assert
        assertEquals(0, favoriteRecipeDBRepository.count());
    }
}
