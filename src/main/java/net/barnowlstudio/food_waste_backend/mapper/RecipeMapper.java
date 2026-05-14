package net.barnowlstudio.food_waste_backend.mapper;

import net.barnowlstudio.food_waste_backend.domain.Recipe;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.RecipeResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RecipeMapper {
    Recipe toDomain (RecipeResponse dto);
    RecipeResponse toResponse(Recipe domain);
}
