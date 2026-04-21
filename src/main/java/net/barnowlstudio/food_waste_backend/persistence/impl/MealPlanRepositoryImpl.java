package net.barnowlstudio.food_waste_backend.persistence.impl;

import net.barnowlstudio.food_waste_backend.domain.MealPlan;
import net.barnowlstudio.food_waste_backend.persistence.MealPlanRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.MealPlanDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.entity.MealPlanEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class MealPlanRepositoryImpl implements MealPlanRepository {

    private final MealPlanDBRepository mealPlanDBRepository;

    public MealPlanRepositoryImpl(MealPlanDBRepository mealPlanDBRepository) {
        this.mealPlanDBRepository = mealPlanDBRepository;
    }

    @Override
    public List<MealPlan> getUserMealPlans(String email) {
        Optional<List<MealPlanEntity>> retrievedMealPlans = mealPlanDBRepository.findByUserId()
        return Optional.empty();
    }

    @Override
    public void addMealPlanToUser(MealPlan mealPlan) {

    }

    private MealPlan mapToDomain(MealPlanEntity mealPlanEntity) {
        return MealPlan.builder()
                .id(mealPlanEntity.getId())
                .name(mealPlanEntity.getName())
                .build();
    }
}
