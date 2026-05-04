package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.Exceptions.DuplicateEmailException;
import net.barnowlstudio.food_waste_backend.Exceptions.IncorrectPasswordException;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.business.UserService;
import net.barnowlstudio.food_waste_backend.domain.ChangePassword;
import net.barnowlstudio.food_waste_backend.domain.UpdateUser;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.dto.response.user.GetUserResponse;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public GetUserResponse getUserByEmail(String email) {
        if (email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be blank");
        }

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

        // Makes sure user isn't trying to change email to an existing user's email
        if (!existing.getEmail().equals(request.getEmail())){
            if(userRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new DuplicateEmailException(request.getEmail());
            }
        }

        User updated = User.builder()
                .id(existing.getId())
                .email(request.getEmail())
                .name(request.getName())
                .build();

        userRepository.update(updated);
    }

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
