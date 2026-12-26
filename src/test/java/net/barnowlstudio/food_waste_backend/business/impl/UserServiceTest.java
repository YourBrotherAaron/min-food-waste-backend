package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.Exceptions.IncorrectPasswordException;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.business.EmailVerificationService;
import net.barnowlstudio.food_waste_backend.business.PasswordResetService;
import net.barnowlstudio.food_waste_backend.business.RefreshTokenService;
import net.barnowlstudio.food_waste_backend.domain.AuthSession;
import net.barnowlstudio.food_waste_backend.domain.IssuedRefreshToken;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private AuthSessionFactory authSessionFactory;

    @Mock
    private EmailVerificationService emailVerificationService;

    @Mock
    private PasswordResetService passwordResetService;

    @InjectMocks
    private UserServiceImpl userService;

    private HashMap<Long, User> users;

    @BeforeEach
    void setUp() {
        users = new HashMap<>(Map.of(
                1L, User.builder()
                        .id(1L)
                        .email("user@email.com")
                        .name("user1")
                        .password("encodedPassword123")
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
    void getUserById_ShouldReturnUser_WithAllFields() {
        User existing = users.get(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        User response = userService.getUserById(1L);

        assertNotNull(response);
        assertEquals(existing.getId(), response.getId());
        assertEquals(existing.getEmail(), response.getEmail());
        assertEquals(existing.getName(), response.getName());
        verify(userRepository).findById(1L);
    }

    @Test
    void getUserById_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserById(999L));
        verify(userRepository).findById(999L);
    }

    @Test
    void updateUser_ShouldUpdateSuccessfully_WhenEmailIsUnchanged() {
        User existing = users.get(1L);
        when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        User response = userService.updateUser(1L, " USER@email.com", "updatedName", null);

        verifyNoInteractions(emailVerificationService, passwordEncoder);
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals(existing.getId(), captor.getValue().getId());
        assertEquals(existing.getEmail(), captor.getValue().getEmail());
        assertEquals("updatedName", captor.getValue().getName());
        assertEquals(existing.getPassword(), captor.getValue().getPassword());
        assertEquals(captor.getValue(), response);
    }

    @Test
    void updateUser_ShouldUpdateSuccessfully_ButKeepTheEmail_UntilTheNewOneIsConfirmed() {
        User existing = users.get(1L);
        String newEmail = "new@email.com";
        when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches("plainPassword", existing.getPassword())).thenReturn(true);
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        User response = userService.updateUser(1L, newEmail, "updatedName", "plainPassword");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals(existing.getId(), captor.getValue().getId());
        assertEquals(existing.getEmail(), captor.getValue().getEmail());
        assertEquals("updatedName", captor.getValue().getName());
        assertEquals(existing.getPassword(), captor.getValue().getPassword());
        assertEquals(captor.getValue(), response);
        verify(emailVerificationService).requestEmailChange(captor.getValue(), newEmail);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "wrongPassword"})
    void updateUser_ShouldChangeNothing_WhenTheEmailChangesWithoutTheRightPassword(String password) {
        when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(users.get(1L)));

        assertThrows(IncorrectPasswordException.class,
                () -> userService.updateUser(1L, "new@email.com", "updatedName", password));

        verify(userRepository, never()).save(any());
        verifyNoInteractions(emailVerificationService);
    }

    @Test
    void updateUser_ShouldKeepExistingEmail_WhenNewEmailIsNull() {
        User existing = users.get(1L);
        when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        userService.updateUser(1L, null, "updatedName", null);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals(existing.getEmail(), captor.getValue().getEmail());
    }

    @Test
    void updateUser_ShouldKeepExistingName_WhenNewNameIsNull() {
        User existing = users.get(1L);
        when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        userService.updateUser(1L, existing.getEmail(), null, null);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals(existing.getName(), captor.getValue().getName());
    }

    @Test
    void updateUser_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        when(userRepository.findByIdForUpdate(999L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> userService.updateUser(999L, "new@email.com", "name", "plainPassword"));

        verify(userRepository, never()).save(any());
    }

    @Test
    void changePassword_ShouldUpdateSuccessfully_WhenCurrentPasswordIsCorrect() {
        User existing = users.get(1L);
        String rawCurrentPassword = "plainPassword";
        String rawNewPassword = "newPlainPassword";
        String encodedNewPassword = "encodedNewPassword";

        when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches(rawCurrentPassword, existing.getPassword())).thenReturn(true);
        when(passwordEncoder.encode(rawNewPassword)).thenReturn(encodedNewPassword);
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        AuthSession newSession = new AuthSession(existing, "access", new IssuedRefreshToken("refresh", Instant.now()));
        when(authSessionFactory.openFor(any())).thenReturn(newSession);

        AuthSession response = userService.changePassword(1L, rawCurrentPassword, rawNewPassword);

        // Other sessions must be ended before the new one opens, or it would be revoked as well
        InOrder inOrder = inOrder(refreshTokenService, authSessionFactory);
        inOrder.verify(refreshTokenService).revokeAllForUser(1L);
        inOrder.verify(authSessionFactory).openFor(any());
        assertEquals(newSession, response);
        verify(emailVerificationService).cancelEmailChange(1L);
        verify(passwordResetService).cancelReset(1L);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals(existing.getId(), captor.getValue().getId());
        assertEquals(existing.getEmail(), captor.getValue().getEmail());
        assertEquals(existing.getName(), captor.getValue().getName());
        assertEquals(encodedNewPassword, captor.getValue().getPassword());
    }

    @Test
    void changePassword_ShouldThrowIncorrectPasswordException_WhenCurrentPasswordIsWrong() {
        User existing = users.get(1L);
        when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches("wrongPassword", existing.getPassword())).thenReturn(false);


        assertThrows(IncorrectPasswordException.class,
                () -> userService.changePassword(1L, "wrongPassword", "newPassword"));

        verifyNoInteractions(refreshTokenService, authSessionFactory);
        verify(userRepository, never()).save(any());
    }

    @Test
    void changePassword_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        when(userRepository.findByIdForUpdate(999L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> userService.changePassword(999L, "currentPassword", "newPassword"));

        verify(userRepository, never()).save(any());
    }
}
