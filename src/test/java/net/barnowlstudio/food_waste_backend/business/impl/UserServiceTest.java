package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.Exceptions.DuplicateEmailException;
import net.barnowlstudio.food_waste_backend.Exceptions.IncorrectPasswordException;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.business.AuthService;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.dto.response.user.AuthResponse;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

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
    private AuthService authService;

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

    // --- GET USER ---

    @Test
    void getUserByEmail_ShouldReturnUser_WithAllFields() {
        User existing = users.get(1L);
        when(userRepository.findByEmail(existing.getEmail())).thenReturn(Optional.of(existing));

        User response = userService.getUserByEmail(existing.getEmail());

        assertNotNull(response);
        assertEquals(existing.getId(), response.getId());
        assertEquals(existing.getEmail(), response.getEmail());
        assertEquals(existing.getName(), response.getName());
        verify(userRepository).findByEmail(existing.getEmail());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void etUserByEmail_ShouldThrowIllegalArgumentException_WhenEmailIsNullOrEmpty(String email) {
        assertThrows(IllegalArgumentException.class, () -> userService.getUserByEmail(email));
        verify(userRepository, never()).findByEmail(anyString());
    }

    @Test
    void getUserByEmail_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        String invalidEmail = "invalid@email.com";
        when(userRepository.findByEmail(invalidEmail)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserByEmail(invalidEmail));
        verify(userRepository).findByEmail(invalidEmail);
    }

    // --- UPDATE USER ---

    @Test
    void updateUser_ShouldUpdateSuccessfully_WhenEmailIsUnchanged() {
        User existing = users.get(1L);
        AuthResponse expectedResponse = AuthResponse.builder().id(existing.getId()).email(existing.getEmail()).name("updatedName").token("token").build();
        when(userRepository.findByEmail(existing.getEmail())).thenReturn(Optional.of(existing));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(authService.generateAuthResponse(any())).thenReturn(expectedResponse);

        AuthResponse response = userService.updateUser(existing.getEmail(), existing.getEmail(), "updatedName");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals(existing.getId(), captor.getValue().getId());
        assertEquals(existing.getEmail(), captor.getValue().getEmail());
        assertEquals("updatedName", captor.getValue().getName());
        assertEquals(existing.getPassword(), captor.getValue().getPassword());
        assertEquals(expectedResponse, response);
    }

    @Test
    void updateUser_ShouldUpdateSuccessfully_WhenEmailIsChangedAndNotTaken() {
        User existing = users.get(1L);
        String newEmail = "new@email.com";
        AuthResponse expectedResponse = AuthResponse.builder().id(existing.getId()).email(newEmail).name("updatedName").token("newtoken").build();
        when(userRepository.findByEmail(existing.getEmail())).thenReturn(Optional.of(existing));
        when(userRepository.findByEmail(newEmail)).thenReturn(Optional.empty());
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(authService.generateAuthResponse(any())).thenReturn(expectedResponse);

        AuthResponse response = userService.updateUser(existing.getEmail(), newEmail, "updatedName");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals(existing.getId(), captor.getValue().getId());
        assertEquals(newEmail, captor.getValue().getEmail());
        assertEquals("updatedName", captor.getValue().getName());
        assertEquals(existing.getPassword(), captor.getValue().getPassword());
        assertEquals(expectedResponse, response);
    }

    @Test
    void updateUser_ShouldKeepExistingEmail_WhenNewEmailIsNull() {
        User existing = users.get(1L);
        when(userRepository.findByEmail(existing.getEmail())).thenReturn(Optional.of(existing));
        when(userRepository.findByEmail(null)).thenReturn(Optional.empty());
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(authService.generateAuthResponse(any())).thenReturn(AuthResponse.builder().build());

        userService.updateUser(existing.getEmail(), null, "updatedName");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals(existing.getEmail(), captor.getValue().getEmail());
    }

    @Test
    void updateUser_ShouldKeepExistingName_WhenNewNameIsNull() {
        User existing = users.get(1L);
        when(userRepository.findByEmail(existing.getEmail())).thenReturn(Optional.of(existing));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(authService.generateAuthResponse(any())).thenReturn(AuthResponse.builder().build());

        userService.updateUser(existing.getEmail(), existing.getEmail(), null);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals(existing.getName(), captor.getValue().getName());
    }

    @Test
    void updateUser_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        String invalidEmail = "invalid@email.com";
        when(userRepository.findByEmail(invalidEmail)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> userService.updateUser(invalidEmail, "new@email.com", "name"));

        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUser_ShouldThrowDuplicateEmailException_WhenNewEmailIsTaken() {
        User existing = users.get(1L);
        User otherUser = users.get(2L);
        when(userRepository.findByEmail(existing.getEmail())).thenReturn(Optional.of(existing));
        when(userRepository.findByEmail(otherUser.getEmail())).thenReturn(Optional.of(otherUser));

        String existingEmail = existing.getEmail();
        String otherEmail = otherUser.getEmail();

        assertThrows(DuplicateEmailException.class,
                () -> userService.updateUser(existingEmail, otherEmail, "name"));

        verify(userRepository, never()).save(any());
    }

    // --- CHANGE PASSWORD ---

    @Test
    void changePassword_ShouldUpdateSuccessfully_WhenCurrentPasswordIsCorrect() {
        User existing = users.get(1L);
        String rawCurrentPassword = "plainPassword";
        String rawNewPassword = "newPlainPassword";
        String encodedNewPassword = "encodedNewPassword";

        when(userRepository.findByEmail(existing.getEmail())).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches(rawCurrentPassword, existing.getPassword())).thenReturn(true);
        when(passwordEncoder.encode(rawNewPassword)).thenReturn(encodedNewPassword);

        userService.changePassword(existing.getEmail(), rawCurrentPassword, rawNewPassword);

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
        when(userRepository.findByEmail(existing.getEmail())).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches("wrongPassword", existing.getPassword())).thenReturn(false);

        String existingEmail = existing.getEmail();

        assertThrows(IncorrectPasswordException.class,
                () -> userService.changePassword(existingEmail, "wrongPassword", "newPassword"));

        verify(userRepository, never()).save(any());
    }

    @Test
    void changePassword_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        String invalidEmail = "invalid@email.com";
        when(userRepository.findByEmail(invalidEmail)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> userService.changePassword(invalidEmail, "currentPassword", "newPassword"));

        verify(userRepository, never()).save(any());
    }
}
