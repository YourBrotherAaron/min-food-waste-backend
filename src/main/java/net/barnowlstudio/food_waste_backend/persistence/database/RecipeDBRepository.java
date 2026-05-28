package net.barnowlstudio.food_waste_backend.persistence.database;

import net.barnowlstudio.food_waste_backend.persistence.entity.DetailedRecipeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RecipeDBRepository extends JpaRepository<DetailedRecipeEntity, Long> {
    Optional<DetailedRecipeEntity> findByExternalRecipeId(Long externalRecipeId);
}
