package net.barnowlstudio.food_waste_backend.dto.response.mealplans;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MealPlanResponse {
    private Long id;
    private String name;
    private LocalDateTime createdAt;
    private List<MealResponse> meals;
}
