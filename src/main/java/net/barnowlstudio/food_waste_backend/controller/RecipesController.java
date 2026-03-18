package net.barnowlstudio.food_waste_backend.controller;

import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.ISpoonacularService;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.DetailedRecipeResponse;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.PagedRecipesResponse;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.RecipeResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/recipes")
@CrossOrigin(origins = "*")             // TODO: Eventually move it to a config class
@RequiredArgsConstructor
public class RecipesController {
    private final ISpoonacularService spoonacularService;

    @GetMapping("/load-recipes")
    public ResponseEntity<PagedRecipesResponse> getRecipes(
            @RequestParam(defaultValue = "0") @Min(0) int offset
    ) {
        PagedRecipesResponse response = spoonacularService.getRecipes(offset);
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
}
