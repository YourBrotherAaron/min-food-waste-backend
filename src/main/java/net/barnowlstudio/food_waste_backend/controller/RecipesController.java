package net.barnowlstudio.food_waste_backend.controller;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.SpoonacularService;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.DetailedRecipeResponse;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.RecipeResponse;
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
    public ResponseEntity<List<DetailedRecipeResponse>> getRecipesBulk(@RequestParam List<Long> ids) {
        List<DetailedRecipeResponse> response = spoonacularService.getBulkRecipesByIds(ids);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<List<RecipeResponse>>  getRecipesByName(
        @RequestParam String value
    ) {
        List<RecipeResponse> response = spoonacularService.getRecipesByName(value);
        return ResponseEntity.ok(response);
    }
}
