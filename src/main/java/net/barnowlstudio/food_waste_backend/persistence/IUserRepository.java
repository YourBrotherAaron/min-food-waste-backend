package net.barnowlstudio.food_waste_backend.persistence;

import net.barnowlstudio.food_waste_backend.persistence.entity.UserEntity;

import java.util.Optional;

public interface IUserRepository {
    UserEntity save(UserEntity user);
    Optional<UserEntity> findById(Long id);
    Optional<UserEntity> findByEmail(String email);
    void updateUser(UserEntity user);
}
