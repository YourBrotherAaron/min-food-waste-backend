package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.Exceptions.DuplicateEmailException;
import net.barnowlstudio.food_waste_backend.business.AuthService;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.domain.UserPrincipal;
import net.barnowlstudio.food_waste_backend.dto.response.user.AuthResponse;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    @Override
    public AuthResponse register(String email, String name, String password) {
        if (userRepository.findByEmail(email).isPresent()){
            throw new DuplicateEmailException(email);
        }

        User toSave = User.builder()
                .email(email)
                .name(name)
                .password(passwordEncoder.encode(password))
                .build();

        User saved = userRepository.save(toSave);

        return generateAuthResponse(saved);
    }

    @Override
    public AuthResponse login(String email, String password) {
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

        User user = userDetails.getUser();

        return generateAuthResponse(user);
    }

    @Override
    public AuthResponse generateAuthResponse(User user) {
        String token = jwtService.generateToken(new UserPrincipal(user));

        return AuthResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .token(token).build();
    }
}
