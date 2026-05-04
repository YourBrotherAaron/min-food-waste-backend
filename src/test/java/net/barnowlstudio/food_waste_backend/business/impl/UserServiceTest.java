package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.Exceptions.DuplicateEmailException;
import net.barnowlstudio.food_waste_backend.Exceptions.IncorrectPasswordException;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.domain.ChangePassword;
import net.barnowlstudio.food_waste_backend.domain.UpdateUser;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.dto.response.user.GetUserResponse;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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

    // --- GET USER ---

    @Test
    void getUserByEmail_ShouldReturnGetUserResponse_WithAllFields() {
        // Arrange
        User existing = users.get(1L);
        when(userRepository.findByEmail(existing.getEmail())).thenReturn(Optional.of(existing));

        // Act
        GetUserResponse response = userService.getUserByEmail(existing.getEmail());

        // Assert
        assertNotNull(response);
        assertEquals(existing.getId(), response.getId());
        assertEquals(existing.getEmail(), response.getEmail());
        assertEquals(existing.getName(), response.getName());

        verify(userRepository).findByEmail(existing.getEmail());
    }

    @Test
    void getUser_ShouldThrowIllegalArgumentException_WhenEmailIsBlank() {
        // Arrange
        String blankEmail = "";

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> userService.getUserByEmail(blankEmail));

        verify(userRepository, never()).findByEmail(anyString());
    }

    @Test
    void getUser_ShouldThrowIllegalArgumentException_WhenEmailIsWhitespace() {
        // Arrange
        String blankEmail = "   ";

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> userService.getUserByEmail(blankEmail));

        verify(userRepository, never()).findByEmail(anyString());
    }

    @Test
    void getUser_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        // Arrange
        String invalidEmail = "Invalid@email.com";

        when(userRepository.findByEmail(invalidEmail))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(UserNotFoundException.class, () -> userService.getUserByEmail(invalidEmail));

        verify(userRepository).findByEmail(invalidEmail);
    }

    // --- UPDATE USER ---

    @Test
    void updateUser_ShouldUpdateSuccessfully_WhenEmailIsUnchanged() {
        // Arrange
        User existing = users.get(1L);
        UpdateUser request = UpdateUser.builder()
                .currentEmail(existing.getEmail())
                .email(existing.getEmail())
                .name("updatedName")
                .build();

        when(userRepository.findByEmail(request.getCurrentEmail())).thenReturn(Optional.of(existing));

        // Act
        userService.updateUser(request);

        // Assert
        verify(userRepository).update(User.builder()
                .id(existing.getId())
                .email(request.getEmail())
                .name(request.getName())
                .build());
    }

    @Test
    void updateUser_ShouldUpdateSuccessfully_WhenEmailIsChangedAndNotTaken() {
        // Arrange
        User existing = users.get(1L);
        UpdateUser request = UpdateUser.builder()
                .currentEmail(existing.getEmail())
                .email("newEmail")
                .name("updatedName")
                .build();

        when(userRepository.findByEmail(request.getCurrentEmail())).thenReturn(Optional.of(existing));
        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());

        // Act
        userService.updateUser(request);

        // Assert
        verify(userRepository).update(User.builder()
                .id(existing.getId())
                .email(request.getEmail())
                .name(request.getName())
                .build());
    }

    @Test
    void updateUser_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        // Arrange
        UpdateUser request = UpdateUser.builder()
                .currentEmail("Invalid@email.com")
                .email("email@email.com")
                .name("name")
                .build();

        when(userRepository.findByEmail(request.getCurrentEmail())).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(UserNotFoundException.class, () -> userService.updateUser(request));
        verify(userRepository, never()).update(any(User.class));
    }

    @Test
    void updateUser_ShouldThrowDuplicateEmailException_WhenEmailIsTaken() {
        // Arrange
        User existing = users.get(1L);
        User otherUser = users.get(2L);

        UpdateUser request = UpdateUser.builder()
                .currentEmail(existing.getEmail())
                .email(otherUser.getEmail())
                .name("name")
                .build();

        when(userRepository.findByEmail(request.getCurrentEmail())).thenReturn(Optional.of(existing));
        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(otherUser));

        // Act + Assert
        assertThrows(DuplicateEmailException.class, () -> userService.updateUser(request));
        verify(userRepository, never()).update(any(User.class));
    }

    // --- CHANGE PASSWORD ---

    @Test
    void changePassword_ShouldUpdateSuccessfully_WhenCurrentPasswordIsCorrect() {
        // Arrange
        User existing = users.get(1L);
        ChangePassword request = ChangePassword.builder()
                .email(existing.getEmail())
                .currentPassword(existing.getPassword())
                .newPassword("newPassword")
                .build();

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches(request.getCurrentPassword(), existing.getPassword())).thenReturn(true);

        // Act
        userService.changePassword(request);

        // Assert
        verify(userRepository).update(User.builder()
                .id(existing.getId())
                .email(existing.getEmail())
                .name(existing.getName())
                .password(request.getNewPassword())
                .build());
    }

    @Test
    void changePassword_ShouldThrowIncorrectPasswordException_WhenCurrentPasswordIsWrong() {
        // Arrange
        User existing = users.get(1L);
        ChangePassword request = ChangePassword.builder()
                .email(existing.getEmail())
                .currentPassword("wrongPassword")
                .newPassword("newPassword")
                .build();

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches(request.getCurrentPassword(), existing.getPassword())).thenReturn(false);

        // Act + Assert
        assertThrows(IncorrectPasswordException.class, () -> userService.changePassword(request));
        verify(userRepository, never()).update(any(User.class));
    }

    @Test
    void changePassword_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        // Arrange
        ChangePassword request = ChangePassword.builder()
                .email("Invalid@email.com")
                .currentPassword("currentPassword")
                .newPassword("newPassword")
                .build();

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());

        // Arrange + Assert
        assertThrows(UserNotFoundException.class, () -> userService.changePassword(request));
        verify(userRepository, never()).update(any(User.class));
    }
}