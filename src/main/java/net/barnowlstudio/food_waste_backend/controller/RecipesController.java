package net.barnowlstudio.food_waste_backend.controller;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.SpoonacularService;
import net.barnowlstudio.food_waste_backend.domain.DetailedRecipe;
import net.barnowlstudio.food_waste_backend.dto.DetailedRecipeDTO;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.RecipeResponse;
import net.barnowlstudio.food_waste_backend.mapper.DetailedRecipeMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipesController {
    private final SpoonacularService spoonacularService;
    private final DetailedRecipeMapper detailedRecipeMapper;

    @GetMapping("/load-recipes")
    public ResponseEntity<List<RecipeResponse>> getRecipes() {
        List<RecipeResponse> response = spoonacularService.getRecipes();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecipeResponse> getRecipeById(@PathVariable long id){
        RecipeResponse response = spoonacularService.getRecipeById(id);
        return ResponseEntity.ok(response);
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
        @RequestParam String value
    ) {
        List<RecipeResponse> response = spoonacularService.getRecipesByName(value);
        return ResponseEntity.ok(response);
    }
}
