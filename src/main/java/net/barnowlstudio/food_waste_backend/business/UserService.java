package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.domain.AuthSession;
import net.barnowlstudio.food_waste_backend.domain.User;

public interface UserService {

    User getUserById(Long userId);

    /** A different email needs the current password. Null keeps the email or name as it is. */
    User updateUser(Long userId, String newEmail, String newName, String currentPassword);

    /** Ends every session of the user and returns a new one for this device. */
    AuthSession changePassword(Long userId, String currentPassword, String newPassword);
}
