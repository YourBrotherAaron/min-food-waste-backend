package net.barnowlstudio.food_waste_backend.persistence.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.domain.Meal;
import net.barnowlstudio.food_waste_backend.domain.MealPlan;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.persistence.MealPlanRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.MealDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.MealPlanDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.UserDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.entity.MealEntity;
import net.barnowlstudio.food_waste_backend.persistence.entity.MealPlanEntity;
import net.barnowlstudio.food_waste_backend.persistence.entity.UserEntity;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class MealPlanRepositoryImpl implements MealPlanRepository {
    private final MealPlanDBRepository mealPlanDBRepository;
    private final MealDBRepository mealDBRepository;
    private final UserDBRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<MealPlan> getUserMealPlans(String email) {
        UserEntity foundUser = userRepository.findByEmail(email)
                .orElseThrow(() -> UserNotFoundException.byEmail(email));

        List<MealPlanEntity> retrievedMealPlans = mealPlanDBRepository.findByUser_Id(foundUser.getId());

        return retrievedMealPlans.stream()
                .map(this::mapToDomain)
                .toList();
    }

    @Override
    @Transactional
    public MealPlan addMealPlanToUser(String email, MealPlan request) {
        UserEntity foundUser = userRepository.findByEmail(email)
                .orElseThrow(() -> UserNotFoundException.byEmail(email));

        List<MealEntity> resolvedMeals = request.getMeals().stream()
                .map(this::findOrCreateMealEntity)
                .toList();

        MealPlanEntity mealPlanToSave = MealPlanEntity.builder()
                .name(request.getName())
                .createdAt(request.getCreatedAt() != null ? request.getCreatedAt() : LocalDateTime.now())
                .user(foundUser)
                .meals(resolvedMeals)
                .build();

        MealPlanEntity saved = mealPlanDBRepository.save(mealPlanToSave);
        return mapToDomain(saved);
    }

    private MealPlan mapToDomain(MealPlanEntity mealPlanEntity) {
        return MealPlan.builder()
                .id(mealPlanEntity.getId())
                .name(mealPlanEntity.getName())
                .createdAt(mealPlanEntity.getCreatedAt())
                .user(mapUserToDomain(mealPlanEntity.getUser()))
                .meals(mealPlanEntity.getMeals().stream()
                        .map(this::mapMealToDomain)
                        .toList())
                .build();
    }

    private User mapUserToDomain(UserEntity userEntity) {
        return User.builder()
                .id(userEntity.getId())
                .email(userEntity.getEmail())
                .name(userEntity.getName())
                .build();
    }

    private Meal mapMealToDomain(MealEntity mealEntity) {
        return Meal.builder()
                .id(mealEntity.getId())
                .recipeId(mealEntity.getRecipeId())
                .recipeName(mealEntity.getRecipeName())
                .imageUrl(mealEntity.getImageUrl())
                .build();
    }

    private MealEntity findOrCreateMealEntity(Meal meal) {
        return mealDBRepository.findByRecipeId(meal.getRecipeId())
                .orElseGet(() -> mealDBRepository.save(
                        MealEntity.builder()
                                .recipeId(meal.getRecipeId())
                                .recipeName(meal.getRecipeName())
                                .imageUrl(meal.getImageUrl())
                                .build()
                ));
    }
}