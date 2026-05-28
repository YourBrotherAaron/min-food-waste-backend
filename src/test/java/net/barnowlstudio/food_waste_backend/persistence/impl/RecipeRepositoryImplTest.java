package net.barnowlstudio.food_waste_backend.persistence.impl;

import net.barnowlstudio.food_waste_backend.AbstractIntegrationTest;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.persistence.RecipeRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.RecipeDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.entity.DetailedRecipeEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class RecipeRepositoryImplTest extends AbstractIntegrationTest {

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private RecipeDBRepository recipeDBRepository;

    @Test
    void findByExternalRecipeId_ShouldReturnDetailedRecipe_WithAllFields_WhenRecipeIsPresent() {
        Long externalRecipeId = 99L;

        recipeDBRepository.save(DetailedRecipeEntity.builder()
                .externalRecipeId(externalRecipeId)
                .title("pasta")
                .build());

        DetailedRecipe response = recipeRepository.findByExternalRecipeId(externalRecipeId);

        assertEquals(1L, response.getId());
        assertEquals(99L, response.getExternalId());
        assertEquals("pasta", response.getTitle());
    }

    @Test
    void findByExternalRecipeId_ShouldReturnNull_WhenRecipeDoesNotExist() {
        DetailedRecipe response = recipeRepository.findByExternalRecipeId(99L);

        assertNull(response);
    }
}
