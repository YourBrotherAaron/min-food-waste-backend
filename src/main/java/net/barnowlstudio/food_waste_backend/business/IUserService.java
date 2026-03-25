package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.domain.ChangePassword;
import net.barnowlstudio.food_waste_backend.domain.UpdateUser;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.dto.response.user.CreateUserResponse;
import net.barnowlstudio.food_waste_backend.dto.response.user.GetUserByIdResponse;

public interface IUserService {
    GetUserByIdResponse getUserById(Long id);

    CreateUserResponse createUser(User createUserRequest);

    void updateUser (UpdateUser request);

    void changePassword(ChangePassword request);
}
