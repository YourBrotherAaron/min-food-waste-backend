package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.Exceptions.EmailNotVerifiedException;
import net.barnowlstudio.food_waste_backend.business.EmailVerificationService;
import net.barnowlstudio.food_waste_backend.business.RefreshTokenService;
import net.barnowlstudio.food_waste_backend.config.security.JwtService;
import net.barnowlstudio.food_waste_backend.domain.AuthSession;
import net.barnowlstudio.food_waste_backend.domain.IssuedRefreshToken;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.domain.UserPrincipal;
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

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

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
    private AuthSessionFactory authSessionFactory;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private EmailVerificationService emailVerificationService;

    private HashMap<Long, User> users;

    @BeforeEach
    void setUp() {
        users = new HashMap<>(Map.of(
                1L, User.builder()
                        .id(1L)
                        .email("user@email.com")
                        .name("user1")
                        .password("encodedPassword123")
                        .emailVerifiedAt(Instant.now())
                        .build(),
                2L, User.builder()
                        .id(2L)
                        .email("user2@email.com")
                        .name("user2")
                        .password("encodedPassword456")
                        .build()
        ));
    }

    @Test
    void login_ShouldOpenASessionForTheUser() {
        // Arrange
        User existing = users.get(1L);

        UserPrincipal userPrincipal = new UserPrincipal(existing);
        Authentication authentication = mock(Authentication.class);
        doReturn(userPrincipal).when(authentication).getPrincipal();
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        AuthSession session = sessionFor(existing);
        when(authSessionFactory.openFor(existing)).thenReturn(session);

        // Act
        AuthSession response = authService.login(existing.getEmail(), "plainPassword");

        // Assert
        assertEquals(session, response);

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void login_ShouldSendALinkInsteadOfASession_WhenTheEmailIsNotConfirmed() {
        User unverified = users.get(2L);
        Authentication authentication = mock(Authentication.class);
        doReturn(new UserPrincipal(unverified)).when(authentication).getPrincipal();
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        assertThrows(EmailNotVerifiedException.class,
                () -> authService.login("user2@email.com", "plainPassword"));

        verify(emailVerificationService).sendSignupLink(unverified);
        verifyNoInteractions(authSessionFactory);
    }

    @Test
    void login_ShouldThrowException_WhenCredentialsAreInvalid() {
        // Arrange
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        // Act + Assert
        assertThrows(BadCredentialsException.class,
                () -> authService.login("user@email.com", "wrongPassword"));

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verifyNoInteractions(authSessionFactory);
    }

    @Test
    void login_ShouldThrowIllegalStateException_WhenPrincipalIsUnexpectedType() {
        // Arrange
        Authentication authentication = mock(Authentication.class);
        doReturn("not-a-user-principal").when(authentication).getPrincipal();
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        // Act + Assert
        assertThrows(IllegalStateException.class,
                () -> authService.login("user@email.com", "password"));

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verifyNoInteractions(authSessionFactory);
    }

    private AuthSession sessionFor(User user) {
        return new AuthSession(user, "access", new IssuedRefreshToken("refresh", Instant.now()));
    }
}
