package net.barnowlstudio.food_waste_backend.persistence.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.domain.*;
import net.barnowlstudio.food_waste_backend.mapper.MealPlanEntityMapper;
import net.barnowlstudio.food_waste_backend.persistence.MealPlanRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.MealPlanDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.UserDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.entity.*;
import net.barnowlstudio.food_waste_backend.persistence.util.RecipeEntityResolver;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class MealPlanRepositoryImpl implements MealPlanRepository {
    private final MealPlanDBRepository mealPlanDBRepository;
    private final UserDBRepository userDBRepository;
    private final MealPlanEntityMapper mealPlanEntityMapper;
    private final RecipeEntityResolver recipeEntityResolver;

    @Override
    @Transactional(readOnly = true)
    public List<MealPlan> getUserMealPlans(String email) {
        return mealPlanDBRepository.findByUser_Email(email)
                .stream()
                .map(mealPlanEntityMapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MealPlan findByIdAndUserEmail(Long mealPlanId, String userEmail) {
        return mealPlanDBRepository.findByIdAndUser_Email(mealPlanId, userEmail)
                .map(mealPlanEntityMapper::toDomain)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Meal plan not found"));
    }

    @Override
    @Transactional
    public MealPlan save(String email, MealPlan mealPlan) {
        MealPlanEntity existing = mealPlanDBRepository.findByIdAndUser_Email(mealPlan.getId(), email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Meal plan not found"));

        existing.setName(mealPlan.getName());
        existing.setLastOpened(mealPlan.getLastOpened());

        return mealPlanEntityMapper.toDomain(mealPlanDBRepository.save(existing));
    }

    @Override
    @Transactional
    public MealPlan addMealPlanToUser(String email, MealPlan request) {
        UserEntity foundUser = userDBRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));

        List<DetailedRecipeEntity> resolvedMeals = request.getMeals()
                .stream()
                .map(recipeEntityResolver::findOrCreate)
                .toList();

        MealPlanEntity saved = mealPlanDBRepository.save(MealPlanEntity.builder()
                .name(request.getName())
                .lastOpened(request.getLastOpened())
                .createdAt(request.getCreatedAt())
                .user(foundUser)
                .recipes(resolvedMeals)
                .build());

        return mealPlanEntityMapper.toDomain(saved);
    }

}