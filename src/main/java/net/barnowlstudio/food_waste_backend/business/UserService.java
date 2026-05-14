package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.domain.ChangePassword;
import net.barnowlstudio.food_waste_backend.domain.UpdateUser;
import net.barnowlstudio.food_waste_backend.domain.User;

public interface UserService {

    User getUserByEmail(String email);

    void updateUser (UpdateUser request);

    void changePassword(ChangePassword request);
}
