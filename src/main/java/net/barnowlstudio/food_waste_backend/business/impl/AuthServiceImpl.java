package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.Exceptions.DuplicateEmailException;
import net.barnowlstudio.food_waste_backend.business.AuthService;
import net.barnowlstudio.food_waste_backend.business.RefreshTokenService;
import net.barnowlstudio.food_waste_backend.config.security.JwtService;
import net.barnowlstudio.food_waste_backend.domain.AuthSession;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.domain.UserPrincipal;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final AuthSessionFactory authSessionFactory;
    private final RefreshTokenService refreshTokenService;

    @Override
    @Transactional
    public AuthSession register(String email, String name, String password) {
        if (userRepository.findByEmail(email).isPresent()){
            throw new DuplicateEmailException(email);
        }

        User toSave = User.builder()
                .email(email)
                .name(name)
                .password(passwordEncoder.encode(password))
                .build();

        User saved = userRepository.save(toSave);

        return authSessionFactory.openFor(saved);
    }

    @Override
    public AuthSession login(String email, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        password
                )
        );

        // Sanity check: should never happen unless UserDetailsService is misconfigured
        if (!(authentication.getPrincipal() instanceof UserPrincipal userDetails)) {
            throw new IllegalStateException ("Expected UserPrincipal but got " + authentication.getPrincipal());
        }

        return authSessionFactory.openFor(userDetails.getUser());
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
