package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.Exceptions.EmailNotVerifiedException;
import net.barnowlstudio.food_waste_backend.business.AuthService;
import net.barnowlstudio.food_waste_backend.business.EmailVerificationService;
import net.barnowlstudio.food_waste_backend.business.RefreshTokenService;
import net.barnowlstudio.food_waste_backend.config.security.JwtService;
import net.barnowlstudio.food_waste_backend.domain.AuthSession;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.domain.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmailVerificationService emailVerificationService;
    private final AuthSessionFactory authSessionFactory;
    private final RefreshTokenService refreshTokenService;

    @Override
    public AuthSession login(String email, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        User.normalizeEmail(email),
                        password
                )
        );

        // Sanity check: should never happen unless UserDetailsService is misconfigured
        if (!(authentication.getPrincipal() instanceof UserPrincipal userDetails)) {
            throw new IllegalStateException ("Expected UserPrincipal but got " + authentication.getPrincipal());
        }

        User user = userDetails.getUser();
        if (!user.isEmailVerified()) {
            emailVerificationService.sendSignupLink(user);
            throw new EmailNotVerifiedException();
        }

        return authSessionFactory.openFor(user);
    }

    @Override
    public Optional<AuthSession> refresh(String refreshToken) {
        if (refreshToken == null) {
            return Optional.empty();
        }

        return refreshTokenService.rotateRefreshToken(refreshToken)
                .map(rotated -> new AuthSession(
                        rotated.user(),
                        jwtService.generateAccessToken(rotated.user().getId()),
                        rotated.refreshToken()
                ));
    }

    @Override
    public void logout(String refreshToken) {
        if (refreshToken != null) {
            refreshTokenService.revokeRefreshToken(refreshToken);
        }
    }
}
