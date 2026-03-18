package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.business.ISpoonacularService;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.DetailedRecipeResponse;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.PagedRecipesResponse;
import net.barnowlstudio.food_waste_backend.dto.response.recipes.RecipeResponse;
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
                    .readyInMinutes(45L)
                    .servings(6L)
                    .summary("A light and colorful caprese-inspired dish with fresh tomato, basil, and creamy cheese flavors.")
                    .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(657379L)
                    .title("Pumpkin Soup")
                    .imageUrl("https://img.spoonacular.com/recipes/657379-312x231.jpg")
                    .readyInMinutes(45L)
                    .servings(4L)
                    .summary("A warm and comforting pumpkin soup with a smooth texture and mildly sweet autumn flavor.")
                    .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(1095938L)
                    .title("Lemon, White Wine & Herb Shrimp")
                    .imageUrl("https://img.spoonacular.com/recipes/1095938-312x231.jpg")
                    .readyInMinutes(20L)
                    .servings(4L)
                    .summary("Shrimp cooked in a bright lemon, white wine, and herb sauce for a quick and elegant meal.")
                .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(639672L)
                    .title("Coastal Avocado Salad with Grapes and Shrimp")
                    .imageUrl("https://img.spoonacular.com/recipes/639672-312x231.jpg")
                    .readyInMinutes(45L)
                    .servings(4L)
                    .summary("A fresh coastal-style salad with creamy avocado, sweet grapes, and juicy shrimp.")
                    .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(642619L)
                    .title("Feta Encrusted Salmon")
                    .imageUrl("https://img.spoonacular.com/recipes/642619-312x231.jpg")
                    .readyInMinutes(25L)
                    .servings(4L)
                    .summary("Tender salmon topped with a savory feta crust, perfect for a flavorful weeknight dinner.")
                    .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(643059L)
                    .title("Flank Steak With Garlicky Mediterranean Salad")
                    .imageUrl("https://img.spoonacular.com/recipes/643059-312x231.jpg")
                    .readyInMinutes(15L)
                    .servings(2L)
                    .summary("Quick-cooked flank steak paired with a fresh Mediterranean salad and bold garlic flavor.")
                    .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(1157762L)
                    .title("Crock Pot White Chicken Chili")
                    .imageUrl("https://img.spoonacular.com/recipes/1157762-312x231.jpg")
                    .readyInMinutes(250L)
                    .servings(8L)
                    .summary("A creamy slow-cooked white chicken chili packed with tender chicken and mild spices.")
                    .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(635701L)
                    .title("Boudin")
                    .imageUrl("https://img.spoonacular.com/recipes/635701-312x231.jpg")
                    .readyInMinutes(45L)
                    .servings(6L)
                    .summary("A rich and hearty sausage-style dish with traditional Cajun-inspired flavor.")
                    .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(511785L)
                    .title("Easy Chicken Fricassee")
                    .imageUrl("https://img.spoonacular.com/recipes/511785-312x231.jpg")
                    .readyInMinutes(45L)
                    .servings(4L)
                    .summary("A simple chicken fricassee with tender meat simmered in a creamy savory sauce.")
                    .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(1039293L)
                    .title("Pulled Pork Nachos")
                    .imageUrl("https://img.spoonacular.com/recipes/1039293-312x231.jpg")
                    .readyInMinutes(490L)
                    .servings(8L)
                    .summary("Loaded nachos topped with slow-cooked pulled pork, melty cheese, and bold toppings.")
                    .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(1681387L)
                    .title("Parmesan Turkey Burger with Caramelized Onions")
                    .imageUrl("https://img.spoonacular.com/recipes/1681387-312x231.jpg")
                    .readyInMinutes(45L)
                    .servings(1L)
                    .summary("A juicy turkey burger with parmesan richness and sweet caramelized onions.")
                    .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(1487865L)
                    .title("Easy Cheeseburger Casserole")
                    .imageUrl("https://img.spoonacular.com/recipes/1487865-312x231.jpg")
                    .readyInMinutes(100L)
                    .servings(6L)
                    .summary("A family-style casserole with classic cheeseburger flavors in a baked pasta dish.")
                    .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(642695L)
                    .title("Feta Stuffed Burgers")
                    .imageUrl("https://img.spoonacular.com/recipes/642695-312x231.jpg")
                    .readyInMinutes(45L)
                    .servings(4L)
                    .summary("Savory burgers stuffed with creamy feta cheese for a rich and flavorful bite.")
                    .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(643061L)
                    .title("Flank Steak with Herbed Salsa")
                    .imageUrl("https://img.spoonacular.com/recipes/643061-312x231.jpg")
                    .readyInMinutes(45L)
                    .servings(4L)
                    .summary("Grilled flank steak served with a bright herb salsa for a fresh finishing touch.")
                    .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(918784L)
                    .title("Baked Italian Nachos")
                    .imageUrl("https://img.spoonacular.com/recipes/918784-312x231.png")
                    .readyInMinutes(45L)
                    .servings(2L)
                    .summary("An Italian-style twist on nachos with baked chips, cheese, and savory toppings.")
                    .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(642147L)
                    .title("Easy Weeknight Beef Stroganoff")
                    .imageUrl("https://img.spoonacular.com/recipes/642147-312x231.jpg")
                    .readyInMinutes(45L)
                    .servings(8L)
                    .summary("A quick beef stroganoff with a creamy mushroom sauce, perfect for busy evenings.")
                    .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(654504L)
                    .title("Pancit Bihon (Filipino Pancit)")
                    .imageUrl("https://img.spoonacular.com/recipes/654504-312x231.jpg")
                    .readyInMinutes(45L)
                    .servings(6L)
                    .summary("A traditional Filipino noodle dish with vegetables, meat, and savory seasoning.")
                    .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(636366L)
                    .title("Brussels Sprouts With Salted Eggs")
                    .imageUrl("https://img.spoonacular.com/recipes/636366-312x231.jpg")
                    .readyInMinutes(45L)
                    .servings(1L)
                    .summary("Brussels sprouts cooked with salted eggs for a bold, savory, and unique side dish.")
                    .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(658290L)
                    .title("Rice with Fried Egg and Sausage")
                    .imageUrl("https://img.spoonacular.com/recipes/658290-312x231.jpg")
                    .readyInMinutes(45L)
                    .servings(1L)
                    .summary("A simple and filling rice dish topped with fried egg and flavorful sausage.")
                    .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(658269L)
                    .title("Rice noodle salad with sesame oil dressing")
                    .imageUrl("https://img.spoonacular.com/recipes/658269-312x231.jpg")
                    .readyInMinutes(45L)
                    .servings(3L)
                    .summary("A light rice noodle salad tossed in a fragrant sesame oil dressing.")
                    .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(633677L)
                    .title("Baked Mostaccioli")
                    .imageUrl("https://img.spoonacular.com/recipes/633677-312x231.jpg")
                    .readyInMinutes(45L)
                    .servings(4L)
                    .summary("A baked pasta dish layered with sauce and cheese for a comforting dinner.")
                    .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(656743L)
                    .title("Pork Chops With Bourbon Peach Glaze")
                    .imageUrl("https://img.spoonacular.com/recipes/656743-312x231.jpg")
                    .readyInMinutes(45L)
                    .servings(4L)
                    .summary("Juicy pork chops glazed with a sweet bourbon peach sauce.")
                    .healthScore(49.6f)
                    .build(),
            RecipeResponse.builder()
                    .id(636286L)
                    .title("Brown Butter and Sage Ravioli")
                    .imageUrl("https://img.spoonacular.com/recipes/636286-312x231.jpg")
                    .readyInMinutes(45L)
                    .servings(2L)
                    .summary("Delicate ravioli tossed in nutty brown butter with fragrant sage.")
                    .healthScore(49.6f)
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

    @Override
    public List<DetailedRecipeResponse> getBulkRecipesByIds(List<Long> recipeIds) {
        return List.of();
    }
}
