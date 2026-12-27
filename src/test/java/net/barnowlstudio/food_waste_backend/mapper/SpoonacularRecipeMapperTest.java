package net.barnowlstudio.food_waste_backend.mapper;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.barnowlstudio.food_waste_backend.domain.Ingredient;
import net.barnowlstudio.food_waste_backend.dto.external.SpoonacularExtendedIngredientDto;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpoonacularRecipeMapperTest {
    private final SpoonacularRecipeMapper mapper = Mappers.getMapper(SpoonacularRecipeMapper.class);

    private Ingredient map(String json) throws Exception {
        return mapper.toIngredient(new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .readValue(json, SpoonacularExtendedIngredientDto.class));
    }

    @Test
    void toIngredient_ShouldKeepUsAndMetricAmounts() throws Exception {
        Ingredient fish = map("""
                {"name":"fish","amount":900.0,"unit":"g","measures":{
                  "us":{"amount":1.984,"unitShort":"lb","unitLong":"pounds"},
                  "metric":{"amount":900.0,"unitShort":"g","unitLong":"grams"}}}""");

        assertEquals("1.984 lb", fish.getAmount() + " " + fish.getUnit());
        assertEquals("900.0 g", fish.getMetricAmount() + " " + fish.getMetricUnit());
    }

    @Test
    void toIngredient_ShouldUseTheRecipesOwnAmount_WhenThereAreNoMeasures() throws Exception {
        Ingredient flour = map("""
                {"name":"flour","amount":1.0,"unit":"cup"}""");

        assertEquals("1.0 cup", flour.getAmount() + " " + flour.getUnit());
        assertEquals("1.0 cup", flour.getMetricAmount() + " " + flour.getMetricUnit());
    }
}
