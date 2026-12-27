package net.barnowlstudio.food_waste_backend.controller;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.RecipeRecommendationService;
import net.barnowlstudio.food_waste_backend.business.SpoonacularService;
import net.barnowlstudio.food_waste_backend.config.security.AuthenticatedUser;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.domain.Recipe;
import net.barnowlstudio.food_waste_backend.dto.DetailedRecipeDTO;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.RecipeResponse;
import net.barnowlstudio.food_waste_backend.mapper.DetailedRecipeMapper;
import net.barnowlstudio.food_waste_backend.mapper.RecipeMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipesController {
    private final SpoonacularService spoonacularService;
    private final RecipeRecommendationService recipeRecommendationService;
    private final RecipeMapper recipeMapper;
    private final DetailedRecipeMapper detailedRecipeMapper;

    @GetMapping("/load-recipes")
    public ResponseEntity<List<RecipeResponse>> getRecipes(@AuthenticationPrincipal AuthenticatedUser user) {
        List<Recipe> response = recipeRecommendationService.getRecipes(user.id());
        return ResponseEntity.ok(
                response
                        .stream()
                        .map(recipeMapper::toResponse)
                        .toList()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecipeResponse> getRecipeById(@PathVariable long id){
        Recipe response = spoonacularService.getRecipeById(id);
        return ResponseEntity.ok(recipeMapper.toResponse(response));
    }

    @GetMapping("/bulk")
    public ResponseEntity<List<DetailedRecipeDTO>> getRecipesBulk(@RequestParam List<Long> ids) {
        List<DetailedRecipe> response = spoonacularService.getBulkRecipesByIds(ids);
        return ResponseEntity.ok(response
                .stream()
                .map(detailedRecipeMapper::toDTO)
                .toList()
        );
    }

    @GetMapping("/search")
    public ResponseEntity<List<RecipeResponse>>  getRecipesByName(
        @AuthenticationPrincipal AuthenticatedUser user,
        @RequestParam String value
    ) {
        List<Recipe> response = recipeRecommendationService.searchRecipes(user.id(), value);
        return ResponseEntity.ok(
                response
                        .stream()
                        .map(recipeMapper::toResponse)
                        .toList()
        );
    }
}
