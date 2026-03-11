package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.dto.Request.ChangePasswordRequest;
import net.barnowlstudio.food_waste_backend.dto.Request.CreateUserRequest;
import net.barnowlstudio.food_waste_backend.dto.Request.UpdateUserRequest;
import net.barnowlstudio.food_waste_backend.dto.response.CreateUserResponse;
import net.barnowlstudio.food_waste_backend.dto.response.GetUserByIdResponse;
import net.barnowlstudio.food_waste_backend.persistence.entity.UserEntity;

public interface IUserService {
    GetUserByIdResponse getUserById(Long id);

    CreateUserResponse createUser(UserEntity createUserRequest);

    void updateUser (Long userId, UpdateUserRequest request);

    void changePassword(Long userId, ChangePasswordRequest request);
}
