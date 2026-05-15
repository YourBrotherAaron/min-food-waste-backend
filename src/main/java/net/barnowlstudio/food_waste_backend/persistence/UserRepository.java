package net.barnowlstudio.food_waste_backend.persistence;

import net.barnowlstudio.food_waste_backend.domain.User;

import java.util.Optional;

public interface UserRepository {
    User save(User user);
    User update(String currentEmail, String newEmail, String newName, String newPassword);
    Optional<User> findByEmail(String email);
}
