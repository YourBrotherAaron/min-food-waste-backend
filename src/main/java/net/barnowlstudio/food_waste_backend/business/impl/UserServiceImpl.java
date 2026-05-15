package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.Exceptions.DuplicateEmailException;
import net.barnowlstudio.food_waste_backend.Exceptions.IncorrectPasswordException;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.business.UserService;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User getUserByEmail(String email) {
        if (email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be blank");
        }

        return userRepository.findByEmail(email)
                .orElseThrow(() -> UserNotFoundException.byEmail(email));
    }

    @Override
    public void updateUser(String currentEmail, String newEmail, String newName) {
        // Makes sure user exists (Current email)
        User existing = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> UserNotFoundException.byEmail(currentEmail));

        // Makes sure user isn't trying to change email to an existing user's email
        if (!existing.getEmail().equals(newEmail)
                && userRepository.findByEmail(newEmail).isPresent()) {
            throw new DuplicateEmailException(newEmail);
        }

        userRepository.update(existing.getEmail(), newEmail, newName, null);
    }

    @Override
    public void changePassword(String userEmail, String currentPassword ,String newPassword) {
        User existing = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> UserNotFoundException.byEmail(userEmail));

        if (!passwordEncoder.matches(currentPassword, existing.getPassword())){
            throw new IncorrectPasswordException();
        }

        userRepository.update(userEmail, null, null, passwordEncoder.encode(newPassword));
    }
}
