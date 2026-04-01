package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.Exceptions.DuplicateEmailException;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.domain.UserPrincipal;
import net.barnowlstudio.food_waste_backend.dto.response.user.AuthResponse;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @InjectMocks
    private AuthServiceImpl authService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private UserRepository userRepository;

    private HashMap<Long, User> users;

    @BeforeEach
    void setUp() {
        users = new HashMap<>(Map.of(
                1L, User.builder()
                        .id(1L)
                        .email("user@email.com")
                        .name("user1")
                        .password("password123")
                        .build(),
                2L, User.builder()
                        .id(2L)
                        .email("user2@email.com")
                        .name("user2")
                        .password("password123")
                        .build()
        ));
    }

//    --- REGISTER ---

    @Test
    void register_ShouldReturnAuthResponse_WithAllFields() {
        // Arrange
        User request = User.builder()
                .name("newUser")
                .email("new@email.com")
                .password("password")
                .build();

        User saved = User.builder()
                .id(3L)
                .name(request.getName())
                .email(request.getEmail())
                .password("encodedPassword")
                .build();

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(userRepository.save(request)).thenReturn(saved);
        when(jwtService.generateToken(any())).thenReturn("mocked-jwt-token");

        // Act
        AuthResponse response = authService.register(request);

        // Assert
        assertNotNull(response);
        assertEquals(saved.getId(), response.getId());
        assertEquals(saved.getName(), response.getName());
        assertEquals(saved.getEmail(), response.getEmail());
        assertEquals("mocked-jwt-token", response.getToken());

        verify(userRepository).findByEmail(request.getEmail());
        verify(userRepository).save(request);
        verify(jwtService).generateToken(any());
    }

    @Test
    void register_ShouldThrowDuplicateEmailException_WhenEmailAlreadyExists() {
        // Arrange
        User existing = users.get(1L);
        User request = User.builder()
                .name("name")
                .email(existing.getEmail())
                .password("password")
                .build();

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(existing));

        // Act + Assert
        assertThrows(DuplicateEmailException.class, () -> authService.register(request));
        verify(userRepository).findByEmail(request.getEmail());
        verify(userRepository, never()).save(any(User.class));
        verify(jwtService, never()).generateToken(any());
    }

    // --- LOGIN ---

    @Test
    void login_ShouldReturnAuthResponse_WithAllFields() {
        // Arrange
        User existing = users.get(1L);
        User request = User.builder()
                .email(existing.getEmail())
                .password(existing.getPassword())
                .build();

        UserPrincipal userPrincipal = new UserPrincipal(existing); // use UserPrincipal, not Spring User

        Authentication authentication = mock(Authentication.class);
        doReturn(userPrincipal).when(authentication).getPrincipal();
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(jwtService.generateToken(any())).thenReturn("mock-jwt-token");

        // Act
        AuthResponse response = authService.login(request);

        // Assert
        assertNotNull(response);
        assertEquals(existing.getId(), response.getId());
        assertEquals(existing.getName(), response.getName());
        assertEquals(existing.getEmail(), response.getEmail());
        assertEquals("mock-jwt-token", response.getToken());

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository, never()).findByEmail(any());
        verify(jwtService).generateToken(any());
    }

    @Test
    void login_ShouldThrowException_WhenCredentialsAreInvalid() {
        // Arrange
        User request = User.builder()
                .email("user@email.com")
                .password("wrongPassword")
                .build();

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        // Act + Assert
        assertThrows(BadCredentialsException.class, () -> authService.login(request));

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository, never()).findByEmail(any());
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void login_ShouldThrowIllegalStateException_WhenPrincipalIsUnexpectedType() {
        // Arrange
        User request = User.builder()
                .email("user@email.com")
                .password("password")
                .build();

        Authentication authentication = mock(Authentication.class);
        doReturn("not-a-user-principal").when(authentication).getPrincipal();
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        // Act + Assert
        assertThrows(IllegalStateException.class, () -> authService.login(request));

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtService, never()).generateToken(any());
    }
}
