package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.dto.response.user.AuthResponse;

public interface UserService {

    User getUserByEmail(String email);

    AuthResponse updateUser (String currentEmail, String newEmail, String newName);

    void changePassword(String userEmail, String currentPassword ,String newPassword);
}
