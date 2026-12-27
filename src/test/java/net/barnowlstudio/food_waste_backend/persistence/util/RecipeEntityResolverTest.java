package net.barnowlstudio.food_waste_backend.persistence.util;

import net.barnowlstudio.food_waste_backend.AbstractIntegrationTest;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.domain.Ingredient;
import net.barnowlstudio.food_waste_backend.domain.Instruction;
import net.barnowlstudio.food_waste_backend.mapper.MealPlanEntityMapper;
import net.barnowlstudio.food_waste_backend.persistence.database.IngredientDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.RecipeDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.entity.DetailedRecipeEntity;
import net.barnowlstudio.food_waste_backend.persistence.entity.IngredientEntity;
import net.barnowlstudio.food_waste_backend.persistence.entity.RecipeIngredientEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class RecipeEntityResolverTest extends AbstractIntegrationTest {

    @Autowired
    RecipeEntityResolver resolver;

    @Autowired
    RecipeDBRepository repo;

    @Autowired
    IngredientDBRepository ingredientDBRepository;

    @Autowired
    MealPlanEntityMapper mealPlanEntityMapper;

    @Test
    void findOrCreate_ShouldSaveAndReturnNewRecipeEntity_WhenRecipeDoesNotExist() {
        // Arrange
        DetailedRecipe recipe = DetailedRecipe.builder()
                .externalId(99L)
                .title("pasta")
                .instructions(List.of())
                .ingredients(List.of())
                .build();

        Long recipeCountBefore = repo.count();

        // Act
        DetailedRecipeEntity response = resolver.findOrCreate(recipe);

        Long recipeCountAfter = repo.count();

        //Assert
        assertNotNull(response.getId());
        assertEquals(recipe.getExternalId(), response.getExternalRecipeId());
        assertEquals(recipe.getTitle(), response.getTitle());
        assertNotEquals(recipeCountBefore, recipeCountAfter);
    }

    @Test
    void findOrCreate_ShouldReturnExistingRecipeEntity_WhenRecipeAlreadyExists() {
        DetailedRecipe recipe = DetailedRecipe.builder()
                .externalId(99L)
                .title("pasta")
                .build();

        repo.save(
                DetailedRecipeEntity.builder()
                        .externalRecipeId(99L)
                        .title("pasta")
                        .build()
        );


        DetailedRecipeEntity response = resolver.findOrCreate(recipe);

        assertEquals(recipe.getExternalId(), response.getExternalRecipeId());
        assertEquals(recipe.getTitle(), response.getTitle());
        assertEquals(1, repo.count());
    }

    @Test
    void findOrCreate_ShouldNotCreateDuplicateRecipe_WhenCalledTwiceWithSameExternalId() {
        DetailedRecipe recipe = DetailedRecipe.builder()
                .externalId(99L)
                .title("pasta")
                .ingredients(List.of())
                .instructions(List.of())
                .build();

        resolver.findOrCreate(recipe);
        resolver.findOrCreate(recipe);

        assertEquals(1, repo.count());
    }

    @Test
    void findOrCreate_ShouldReuseExistingIngredientEntity_WhenIngredientAlreadyExistsInDatabase() {
        ingredientDBRepository.save(IngredientEntity.builder()
                .name("garlic")
                .normalizedName("garlic")
                .build());

        DetailedRecipe recipe = DetailedRecipe.builder()
                .externalId(99L)
                .title("pasta")
                .ingredients(List.of(
                        Ingredient.builder().name("garlic").amount("2").unit("cloves").build()
                ))
                .instructions(List.of())
                .build();

        resolver.findOrCreate(recipe);

        assertEquals(1, ingredientDBRepository.count());
    }

    @Test
    void findOrCreate_ShouldKeepBothAmounts_WhenRecipeHasSameIngredientTwice() {
        DetailedRecipe recipe = DetailedRecipe.builder()
                .externalId(99L)
                .title("pasta")
                .ingredients(List.of(
                        Ingredient.builder().name("garlic").amount("2").unit("cloves").build(),
                        Ingredient.builder().name("garlic").amount("4").unit("tsps").build()
                ))
                .instructions(List.of())
                .build();

        DetailedRecipeEntity result = resolver.findOrCreate(recipe);

        assertEquals(1, ingredientDBRepository.count());
        assertEquals(List.of("2", "4"), result.getIngredients().stream().map(RecipeIngredientEntity::getAmount).toList());
        repo.flush();
    }

    @Test
    void findOrCreate_ShouldNormalizeIngredientName_BeforeLookup() {
        ingredientDBRepository.save(IngredientEntity.builder()
                .name("garlic")
                .normalizedName("garlic")
                .build());

        DetailedRecipe recipe = DetailedRecipe.builder()
                .externalId(99L)
                .title("pasta")
                .ingredients(List.of(
                        Ingredient.builder().name("  Garlic  ").amount("2").unit("cloves").build()
                ))
                .instructions(List.of())
                .build();

        resolver.findOrCreate(recipe);

        assertEquals(1, ingredientDBRepository.count());
    }

    @Test
    void findOrCreate_ShouldPersistInstructions_WhenRecipeHasInstructions() {
        DetailedRecipe recipe = DetailedRecipe.builder()
                .externalId(99L)
                .title("pasta")
                .ingredients(List.of())
                .instructions(List.of(
                        Instruction.builder().stepNumber(1L).step("Boil water").build()
                ))
                .build();

        DetailedRecipeEntity result = resolver.findOrCreate(recipe);

        assertEquals(1, result.getInstructions().size());
        assertEquals(1L, result.getInstructions().getFirst().getStepNumber());
        assertEquals("Boil water", result.getInstructions().getFirst().getStep());
    }

    @Test
    void findOrCreate_ShouldPersistIngredients_WithCorrectAmountAndUnit() {
        DetailedRecipe recipe = DetailedRecipe.builder()
                .externalId(99L)
                .title("pasta")
                .ingredients(List.of(
                        Ingredient.builder().name("garlic").amount("2").unit("cloves").build()
                ))
                .instructions(List.of())
                .build();

        DetailedRecipeEntity result = resolver.findOrCreate(recipe);

        assertEquals(1, result.getIngredients().size());
        assertEquals("2", result.getIngredients().getFirst().getAmount());
        assertEquals("cloves", result.getIngredients().getFirst().getUnit());
    }

    @Test
    void findOrCreate_ShouldPersistRecipe_WithNoIngredientsAndNoInstructions() {
        DetailedRecipe recipe = DetailedRecipe.builder()
                .externalId(99L)
                .title("pasta")
                .ingredients(List.of())
                .instructions(List.of())
                .build();

        DetailedRecipeEntity result = resolver.findOrCreate(recipe);

        assertEquals(1, repo.count());
        assertEquals(0, result.getIngredients().size());
        assertEquals(0, result.getInstructions().size());
    }
}
