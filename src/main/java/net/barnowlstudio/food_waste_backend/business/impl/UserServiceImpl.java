package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.Exceptions.DuplicateEmailException;
import net.barnowlstudio.food_waste_backend.Exceptions.IncorrectPasswordException;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.business.RefreshTokenService;
import net.barnowlstudio.food_waste_backend.business.UserService;
import net.barnowlstudio.food_waste_backend.domain.AuthSession;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final AuthSessionFactory authSessionFactory;

    @Override
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }

    // Locks the user, because the save below also writes the password back: without the lock it could undo a
    // password change that happens at the same moment
    @Override
    @Transactional
    public User updateUser(Long userId, String newEmail, String newName) {
        User existing = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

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

        return userRepository.save(updated);
    }

    @Override
    @Transactional
    public AuthSession changePassword(Long userId, String currentPassword, String newPassword) {
        User existing = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        if (!passwordEncoder.matches(currentPassword, existing.getPassword())) {
            throw new IncorrectPasswordException();
        }

        User updated = User.builder()
                .id(existing.getId())
                .email(existing.getEmail())
                .name(existing.getName())
                .password(passwordEncoder.encode(newPassword))
                .build();

        User saved = userRepository.save(updated);
        refreshTokenService.revokeAllForUser(userId);

        return authSessionFactory.openFor(saved);
    }
}
