package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.Exceptions.DuplicateEmailException;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.business.IUserService;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.dto.Request.ChangePasswordRequest;
import net.barnowlstudio.food_waste_backend.dto.Request.UpdateUserRequest;
import net.barnowlstudio.food_waste_backend.dto.response.user.CreateUserResponse;
import net.barnowlstudio.food_waste_backend.dto.response.user.GetUserByIdResponse;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import net.barnowlstudio.food_waste_backend.persistence.entity.UserEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;

import java.util.Optional;

@Service
public class UserService implements IUserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    @Override
    public GetUserByIdResponse getUserById(Long id) {
        //TODO: change this asap
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        return GetUserByIdResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .build();
    }

    @Override
    public CreateUserResponse createUser(User user) {

        if (userRepository.findByEmail(user.getEmail()).isPresent()){
            throw new DuplicateEmailException(user.getEmail());
        }
        User saved = userRepository.save(user);

        return CreateUserResponse.builder()
                .id(saved.getId())
                .email(saved.getEmail())
                .build();
    }

    // UpdateUserRequest should be changed with something else
    @Override
    public void updateUser(Long userId, UpdateUserRequest request) {

    }

    // ChangePasswordRequest should be changed to something else
    @Override
    public void changePassword(Long userId, ChangePasswordRequest request) {

    }
}
