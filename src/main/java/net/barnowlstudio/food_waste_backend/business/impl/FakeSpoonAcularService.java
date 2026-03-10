package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.business.ISpoonacularService;
import net.barnowlstudio.food_waste_backend.dto.response.PagedRecipesResponse;
import net.barnowlstudio.food_waste_backend.dto.response.RecipeResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Profile("fake")
public class FakeSpoonAcularService implements ISpoonacularService {
    @Value("${spoonacular.recipes.pageSize:30}")
    private int PAGE_SIZE;

    private final List<RecipeResponse> fakeRecipes = List.of(
            RecipeResponse.builder()
                    .id(654967L)
                    .title("Pastel Caprese")
                    .imageUrl("https://img.spoonacular.com/recipes/654967-312x231.jpg")
                    .readyInMinutes(45)
                    .servings(6)
                    .build(),
            RecipeResponse.builder()
                    .id(657379L)
                    .title("Pumpkin Soup")
                    .imageUrl("https://img.spoonacular.com/recipes/657379-312x231.jpg")
                    .readyInMinutes(45)
                    .servings(4)
                    .build(),
            RecipeResponse.builder()
                    .id(1095938L)
                    .title("Lemon, White Wine & Herb Shrimp")
                    .imageUrl("https://img.spoonacular.com/recipes/1095938-312x231.jpg")
                    .readyInMinutes(20)
                    .servings(4)
                    .build(),
            RecipeResponse.builder()
                    .id(639672L)
                    .title("Coastal Avocado Salad with Grapes and Shrimp")
                    .imageUrl("https://img.spoonacular.com/recipes/639672-312x231.jpg")
                    .readyInMinutes(45)
                    .servings(4)
                    .build(),
            RecipeResponse.builder()
                    .id(642619L)
                    .title("Feta Encrusted Salmon")
                    .imageUrl("https://img.spoonacular.com/recipes/642619-312x231.jpg")
                    .readyInMinutes(25)
                    .servings(4)
                    .build(),
            RecipeResponse.builder()
                    .id(643059L)
                    .title("Flank Steak With Garlicky Mediterranean Salad")
                    .imageUrl("https://img.spoonacular.com/recipes/643059-312x231.jpg")
                    .readyInMinutes(15)
                    .servings(2)
                    .build(),
            RecipeResponse.builder()
                    .id(1157762L)
                    .title("Crock Pot White Chicken Chili")
                    .imageUrl("https://img.spoonacular.com/recipes/1157762-312x231.jpg")
                    .readyInMinutes(250)
                    .servings(8)
                    .build(),
            RecipeResponse.builder()
                    .id(635701L)
                    .title("Boudin")
                    .imageUrl("https://img.spoonacular.com/recipes/635701-312x231.jpg")
                    .readyInMinutes(45)
                    .servings(6)
                    .build(),
            RecipeResponse.builder()
                    .id(511785L)
                    .title("Easy Chicken Fricassee")
                    .imageUrl("https://img.spoonacular.com/recipes/511785-312x231.jpg")
                    .readyInMinutes(45)
                    .servings(4)
                    .build(),
            RecipeResponse.builder()
                    .id(1039293L)
                    .title("Pulled Pork Nachos")
                    .imageUrl("https://img.spoonacular.com/recipes/1039293-312x231.jpg")
                    .readyInMinutes(490)
                    .servings(8)
                    .build(),
            RecipeResponse.builder()
                    .id(1681387L)
                    .title("Parmesan Turkey Burger with Caramelized Onions")
                    .imageUrl("https://img.spoonacular.com/recipes/1681387-312x231.jpg")
                    .readyInMinutes(45)
                    .servings(1)
                    .build(),
            RecipeResponse.builder()
                    .id(1487865L)
                    .title("Easy Cheeseburger Casserole")
                    .imageUrl("https://img.spoonacular.com/recipes/1487865-312x231.jpg")
                    .readyInMinutes(100)
                    .servings(6)
                    .build(),
            RecipeResponse.builder()
                    .id(642695L)
                    .title("Feta Stuffed Burgers")
                    .imageUrl("https://img.spoonacular.com/recipes/642695-312x231.jpg")
                    .readyInMinutes(45)
                    .servings(4)
                    .build(),
            RecipeResponse.builder()
                    .id(643061L)
                    .title("Flank Steak with Herbed Salsa")
                    .imageUrl("https://img.spoonacular.com/recipes/643061-312x231.jpg")
                    .readyInMinutes(45)
                    .servings(4)
                    .build(),
            RecipeResponse.builder()
                    .id(918784L)
                    .title("Baked Italian Nachos")
                    .imageUrl("https://img.spoonacular.com/recipes/918784-312x231.png")
                    .readyInMinutes(45)
                    .servings(2)
                    .build(),
            RecipeResponse.builder()
                    .id(642147L)
                    .title("Easy Weeknight Beef Stroganoff")
                    .imageUrl("https://img.spoonacular.com/recipes/642147-312x231.jpg")
                    .readyInMinutes(45)
                    .servings(8)
                    .build(),
            RecipeResponse.builder()
                    .id(654504L)
                    .title("Pancit Bihon (Filipino Pancit)")
                    .imageUrl("https://img.spoonacular.com/recipes/654504-312x231.jpg")
                    .readyInMinutes(45)
                    .servings(6)
                    .build(),
            RecipeResponse.builder()
                    .id(636366L)
                    .title("Brussels Sprouts With Salted Eggs")
                    .imageUrl("https://img.spoonacular.com/recipes/636366-312x231.jpg")
                    .readyInMinutes(45)
                    .servings(1)
                    .build(),
            RecipeResponse.builder()
                    .id(658290L)
                    .title("Rice with Fried Egg and Sausage")
                    .imageUrl("https://img.spoonacular.com/recipes/658290-312x231.jpg")
                    .readyInMinutes(45)
                    .servings(1)
                    .build(),
            RecipeResponse.builder()
                    .id(658269L)
                    .title("Rice noodle salad with sesame oil dressing")
                    .imageUrl("https://img.spoonacular.com/recipes/658269-312x231.jpg")
                    .readyInMinutes(45)
                    .servings(3)
                    .build(),
            RecipeResponse.builder()
                    .id(633677L)
                    .title("Baked Mostaccioli")
                    .imageUrl("https://img.spoonacular.com/recipes/633677-312x231.jpg")
                    .readyInMinutes(45)
                    .servings(4)
                    .build(),
            RecipeResponse.builder()
                    .id(656743L)
                    .title("Pork Chops With Bourbon Peach Glaze")
                    .imageUrl("https://img.spoonacular.com/recipes/656743-312x231.jpg")
                    .readyInMinutes(45)
                    .servings(4)
                    .build(),
            RecipeResponse.builder()
                    .id(636286L)
                    .title("Brown Butter and Sage Ravioli")
                    .imageUrl("https://img.spoonacular.com/recipes/636286-312x231.jpg")
                    .readyInMinutes(45)
                    .servings(2)
                    .build()
    );

    @Override
    public PagedRecipesResponse getRecipes(int offset) {
        int totalResults = fakeRecipes.size();

        List<RecipeResponse> page = fakeRecipes.stream()
                .skip(offset)
                .limit(PAGE_SIZE)
                .toList();

        int nextOffset = offset + PAGE_SIZE;
        boolean hasMore = nextOffset < totalResults;

        return PagedRecipesResponse.builder()
                .recipes(page)
                .offset(offset)
                .pageSize(PAGE_SIZE)
                .totalResults(totalResults)
                .nextOffset(nextOffset)
                .hasMore(hasMore)
                .build();
    }

    @Override
    public RecipeResponse getRecipeById(long recipeId) {
        return null;
    }
}
