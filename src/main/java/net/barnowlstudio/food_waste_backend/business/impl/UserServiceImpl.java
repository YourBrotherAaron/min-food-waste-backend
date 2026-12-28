package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.Exceptions.IncorrectPasswordException;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.business.EmailVerificationService;
import net.barnowlstudio.food_waste_backend.business.PasswordResetService;
import net.barnowlstudio.food_waste_backend.business.RefreshTokenService;
import net.barnowlstudio.food_waste_backend.business.UserService;
import net.barnowlstudio.food_waste_backend.domain.AuthSession;
import net.barnowlstudio.food_waste_backend.domain.Units;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static net.barnowlstudio.food_waste_backend.domain.User.normalizeEmail;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final AuthSessionFactory authSessionFactory;
    private final EmailVerificationService emailVerificationService;
    private final PasswordResetService passwordResetService;

    @Override
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }

    // Locks the user, because the save below also writes the password back: without the lock it could undo a
    // password change that happens at the same moment
    @Override
    @Transactional
    public User updateUser(Long userId, String newEmail, String newName, String currentPassword) {
        User existing = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        boolean emailChanges = newEmail != null && !normalizeEmail(newEmail).equals(existing.getEmail());
        // With only a stolen session, someone could otherwise take over the account through "forgot password"
        if (emailChanges) {
            requirePassword(existing, currentPassword);
        }

        User saved = userRepository.save(existing.toBuilder()
                .name(newName != null ? newName : existing.getName())
                .build());

        if (emailChanges) {
            emailVerificationService.requestEmailChange(saved, newEmail);
        }

        return saved;
    }

    @Override
    @Transactional
    public User updateUnits(Long userId, Units units) {
        User existing = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        return userRepository.save(existing.toBuilder().units(units).build());
    }

    @Override
    @Transactional
    public AuthSession changePassword(Long userId, String currentPassword, String newPassword) {
        User existing = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        requirePassword(existing, currentPassword);

        User saved = userRepository.save(existing.toBuilder()
                .password(passwordEncoder.encode(newPassword))
                .build());
        // Whoever had a stolen session could also have asked for a different email
        emailVerificationService.cancelEmailChange(userId);
        passwordResetService.cancelReset(userId);
        refreshTokenService.revokeAllForUser(userId);

        return authSessionFactory.openFor(saved);
    }

    // Needs the password, so nobody can do this on a computer where someone forgot to sign out
    @Override
    @Transactional
    public void deleteAccount(Long userId, String password) {
        User existing = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        requirePassword(existing, password);

        userRepository.deleteById(userId);
    }

    private void requirePassword(User user, String password) {
        if (password == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new IncorrectPasswordException();
        }
    }
}
