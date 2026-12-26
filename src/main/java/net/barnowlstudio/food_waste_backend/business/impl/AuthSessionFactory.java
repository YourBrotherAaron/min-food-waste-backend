package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.business.RefreshTokenService;
import net.barnowlstudio.food_waste_backend.config.security.JwtService;
import net.barnowlstudio.food_waste_backend.domain.AuthSession;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Opens a new session after a sign-up, login or password change. */
@Component
@RequiredArgsConstructor
public class AuthSessionFactory {
    private final UserRepository userRepository;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;

    /**
     * @param user the user as it was when the password was checked. If the password has changed since then, that
     *             change ended all sessions and this login must not start a new one with the old password.
     */
    @Transactional
    public AuthSession openFor(User user) {
        User current = userRepository.findByIdForUpdate(user.getId())
                .filter(User::isEmailVerified)
                .filter(locked -> locked.getPassword().equals(user.getPassword()))
                .orElseThrow(() -> new BadCredentialsException("Account changed during login"));

        return new AuthSession(
                current,
                jwtService.generateAccessToken(current.getId()),
                refreshTokenService.createRefreshToken(current.getId())
        );
    }
}
