package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.Exceptions.DuplicateEmailException;
import net.barnowlstudio.food_waste_backend.Exceptions.IncorrectPasswordException;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.business.AuthService;
import net.barnowlstudio.food_waste_backend.business.UserService;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.dto.response.user.AuthResponse;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;

    @Override
    public User getUserByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be blank");
        }

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new  UserNotFoundException(email));
    }

    @Override
    public AuthResponse updateUser(String currentEmail, String newEmail, String newName) {
        User existing = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new UserNotFoundException(currentEmail));

        if (!existing.getEmail().equals(newEmail)
                && userRepository.findByEmail(newEmail).isPresent()) {
            throw new DuplicateEmailException(newEmail);
        }

        User updated = User.builder()
                .id(existing.getId())
                .email(newEmail != null ? newEmail : existing.getEmail())
                .name(newName != null ? newName : existing.getName())
                .password(existing.getPassword())
                .build();

        User saved = userRepository.save(updated);
        return authService.generateAuthResponse(saved);
    }

    @Override
    public void changePassword(String userEmail, String currentPassword, String newPassword) {
        User existing = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException(userEmail));

        if (!passwordEncoder.matches(currentPassword, existing.getPassword())) {
            throw new IncorrectPasswordException();
        }

        User updated = User.builder()
                .id(existing.getId())
                .email(existing.getEmail())
                .name(existing.getName())
                .password(passwordEncoder.encode(newPassword))
                .build();

        userRepository.save(updated);
    }
}
