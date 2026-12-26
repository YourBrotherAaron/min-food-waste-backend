package net.barnowlstudio.food_waste_backend.persistence.database;

import net.barnowlstudio.food_waste_backend.persistence.entity.UserFavoriteRecipeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FavoriteRecipeDBRepository extends JpaRepository<UserFavoriteRecipeEntity, Long> {

    List<UserFavoriteRecipeEntity> findByUser_Id(Long userId);

    boolean existsByUser_IdAndRecipe_ExternalRecipeId(Long userId, Long externalRecipeId);

    void deleteByUser_IdAndRecipe_ExternalRecipeId(Long userId, Long externalRecipeId);
}
