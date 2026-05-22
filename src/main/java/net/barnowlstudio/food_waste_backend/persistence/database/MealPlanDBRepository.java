package net.barnowlstudio.food_waste_backend.persistence.database;

import net.barnowlstudio.food_waste_backend.persistence.entity.MealPlanEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MealPlanDBRepository extends JpaRepository<MealPlanEntity, Long> {
    List<MealPlanEntity> findByUser_Email(String email);

    Optional<MealPlanEntity> findByIdAndUser_Email(Long id, String email);
}
