package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.domain.User;

public interface UserService {

    User getUserByEmail(String email);

    void updateUser (String currentEmail, String newEmail, String newName);

    void changePassword(String userEmail, String currentPassword ,String newPassword);
}
