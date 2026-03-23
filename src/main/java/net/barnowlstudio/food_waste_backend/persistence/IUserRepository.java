package net.barnowlstudio.food_waste_backend.persistence;

import net.barnowlstudio.food_waste_backend.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IUserRepository extends JpaRepository<UserEntity, Long> {
//    UserEntity save(UserEntity user);
//    Optional<UserEntity> findById(Long id);
    Optional<UserEntity> findByEmail(String email);
//    void updateUser(UserEntity user);
}
