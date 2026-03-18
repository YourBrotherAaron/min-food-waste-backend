package net.barnowlstudio.food_waste_backend.dto.response.recipes;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PagedRecipesResponse {
    private List<RecipeResponse> recipes;

    private int offset;
    private int pageSize;
    private int totalResults;

    private int nextOffset;
    private boolean hasMore;
}
