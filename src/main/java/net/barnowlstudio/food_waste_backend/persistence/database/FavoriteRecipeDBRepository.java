package net.barnowlstudio.food_waste_backend.persistence.database;

import net.barnowlstudio.food_waste_backend.persistence.entity.UserFavoriteRecipeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FavoriteRecipeDBRepository extends JpaRepository<UserFavoriteRecipeEntity, Long> {

    List<UserFavoriteRecipeEntity> findByUser_Email(String email);

    boolean existsByUser_EmailAndRecipe_ExternalRecipeId(String email, Long externalRecipeId);

    void deleteByUser_EmailAndRecipe_ExternalRecipeId(String email, Long externalRecipeId);
}
