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
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Override
    public AuthResponse register(User request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()){
            throw new DuplicateEmailException(request.getEmail());
        }
        User saved = userRepository.save(request);

        String token = jwtService.generateToken(
                new UserPrincipal(
                        saved
                )
        );

        return AuthResponse.builder()
                .id(saved.getId())
                .name(saved.getName())
                .email(saved.getEmail())
                .token(token)
                .build();
    }

    @Override
    public AuthResponse login(User request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // Sanity check: should never happen unless UserDetailsService is misconfigured
        if (!(authentication.getPrincipal() instanceof UserPrincipal userDetails)) {
            throw new IllegalStateException ("Expected UserPrincipal but got " + authentication.getPrincipal());
        }

        User user = userDetails.getUser();

        String token = jwtService.generateToken(userDetails);

        return AuthResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .token(token)
                .build();
    }
}
