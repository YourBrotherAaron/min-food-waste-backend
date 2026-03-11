package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.Exceptions.DuplicateEmailException;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.business.IUserService;
import net.barnowlstudio.food_waste_backend.dto.Request.ChangePasswordRequest;
import net.barnowlstudio.food_waste_backend.dto.Request.CreateUserRequest;
import net.barnowlstudio.food_waste_backend.dto.Request.UpdateUserRequest;
import net.barnowlstudio.food_waste_backend.dto.response.CreateUserResponse;
import net.barnowlstudio.food_waste_backend.dto.response.GetUserByIdResponse;
import net.barnowlstudio.food_waste_backend.persistence.IUserRepository;
import net.barnowlstudio.food_waste_backend.persistence.entity.UserEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService implements IUserService {
    private final IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(IUserRepository userRepository, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public GetUserByIdResponse getUserById(Long id) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        return GetUserByIdResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .build();
    }

    @Override
    public CreateUserResponse createUser(UserEntity userEntity) {

        if (userRepository.findByEmail(userEntity.getEmail()).isPresent()){
            throw new DuplicateEmailException(userEntity.getEmail());
        }

        userEntity.setPassword(passwordEncoder.encode(userEntity.getPassword()));
        UserEntity saved = userRepository.save(userEntity);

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
