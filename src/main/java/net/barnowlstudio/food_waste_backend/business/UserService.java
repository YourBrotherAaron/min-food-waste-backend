package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.domain.AuthSession;
import net.barnowlstudio.food_waste_backend.domain.User;

public interface UserService {

    User getUserById(Long userId);

    User updateUser(Long userId, String newEmail, String newName);

    /** Ends every session of the user and returns a new one for this device. */
    AuthSession changePassword(Long userId, String currentPassword, String newPassword);
}
