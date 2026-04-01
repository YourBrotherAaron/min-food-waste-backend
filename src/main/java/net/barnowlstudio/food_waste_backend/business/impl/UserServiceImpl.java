package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.Exceptions.DuplicateEmailException;
import net.barnowlstudio.food_waste_backend.Exceptions.IncorrectPasswordException;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.business.UserService;
import net.barnowlstudio.food_waste_backend.domain.ChangePassword;
import net.barnowlstudio.food_waste_backend.domain.UpdateUser;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.dto.response.user.CreateUserResponse;
import net.barnowlstudio.food_waste_backend.dto.response.user.GetUserResponse;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public GetUserResponse getUserByEmail(String email) {
        User existing = userRepository.findByEmail(email)
                .orElseThrow(() -> UserNotFoundException.byEmail(email));

        return GetUserResponse.builder()
                .id(existing.getId())
                .email(existing.getEmail())
                .name(existing.getName())
                .build();
    }

    // UpdateUserRequest should be changed with something else
    @Override
    public void updateUser(UpdateUser request) {
        // Makes sure user exists (Current email)
        User existing = userRepository.findByEmail(request.getCurrentEmail())
                .orElseThrow(() -> UserNotFoundException.byEmail(request.getCurrentEmail()));

        // Makes sure user isnt trying to change email to an existing user's email
        if (!existing.getEmail().equals(request.getEmail())){
            if(userRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new DuplicateEmailException(request.getEmail());
            }
        }

        User updated = User.builder()
                .id(existing.getId())
                .email(request.getEmail())
                .name(request.getName())
                .password(existing.getPassword())
                .build();

        userRepository.update(updated);
    }

    // ChangePasswordRequest should be changed to something else
    @Override
    public void changePassword(ChangePassword request) {

        User existing = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> UserNotFoundException.byEmail(request.getEmail()));

        if (!passwordEncoder.matches(request.getCurrentPassword(), existing.getPassword())){
            throw new IncorrectPasswordException();
        }

        User updated = User.builder()
                .id(existing.getId())
                .email(existing.getEmail())
                .name(existing.getName())
                .password(request.getNewPassword())
                .build();

        userRepository.update(updated);
    }
}
