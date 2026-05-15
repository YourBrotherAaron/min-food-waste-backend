package net.barnowlstudio.food_waste_backend.mapper;

import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.domain.Ingredient;
import net.barnowlstudio.food_waste_backend.domain.Instruction;
import net.barnowlstudio.food_waste_backend.domain.MealPlan;
import net.barnowlstudio.food_waste_backend.persistence.entity.*;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface MealPlanEntityMapper {

    // --- Instruction ---

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "recipe", ignore = true)
    InstructionEntity toEntity(Instruction instruction);

    @Mapping(source = "stepNumber", target = "stepNumber")
    @Mapping(source = "step", target = "step")
    Instruction toDomain(InstructionEntity entity);

    // --- Ingredient ---

    @Mapping(source = "ingredient.id", target = "id")
    @Mapping(source = "ingredient.name", target = "name")
    @Mapping(source = "amount", target = "amount")
    @Mapping(source = "unit", target = "unit")
    Ingredient toDomain(RecipeIngredientEntity entity);

    // --- DetailedRecipe ---

    @Mapping(source = "externalRecipeId", target = "externalId")
    @Mapping(source = "instructions", target = "instructions")
    @Mapping(source = "ingredients", target = "ingredients")
    DetailedRecipe toDomain(DetailedRecipeEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(source = "externalId", target = "externalRecipeId")
    @Mapping(target = "instructions", ignore = true)
    @Mapping(target = "ingredients", ignore = true)
    DetailedRecipeEntity toEntity(DetailedRecipe recipe);

    // --- MealPlan ---

    @Mapping(source = "recipes", target = "meals")
    @Mapping(source = "lastOpened", target = "lastOpened")
    MealPlan toDomain(MealPlanEntity entity);
}