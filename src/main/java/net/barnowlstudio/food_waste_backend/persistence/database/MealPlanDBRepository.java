package net.barnowlstudio.food_waste_backend.persistence.database;

import net.barnowlstudio.food_waste_backend.persistence.entity.MealEntity;
import net.barnowlstudio.food_waste_backend.persistence.entity.MealPlanEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MealPlanDBRepository extends JpaRepository<MealPlanEntity, Long> {
    List<MealPlanEntity> findByUserId(Long userId);
}
