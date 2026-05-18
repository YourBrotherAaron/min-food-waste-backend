package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.Exceptions.DuplicateEmailException;
import net.barnowlstudio.food_waste_backend.Exceptions.IncorrectPasswordException;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.domain.User;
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

    @Test
    void getUserByEmail_ShouldThrowIllegalArgumentException_WhenEmailIsBlank() {
        assertThrows(IllegalArgumentException.class, () -> userService.getUserByEmail(""));
        verify(userRepository, never()).findByEmail(anyString());
    }

    @Test
    void getUserByEmail_ShouldThrowIllegalArgumentException_WhenEmailIsWhitespace() {
        assertThrows(IllegalArgumentException.class, () -> userService.getUserByEmail("   "));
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
        when(userRepository.findByEmail(existing.getEmail())).thenReturn(Optional.of(existing));

        userService.updateUser(existing.getEmail(), existing.getEmail(), "updatedName");

        verify(userRepository).update(existing.getEmail(), existing.getEmail(), "updatedName", null);
    }

    @Test
    void updateUser_ShouldUpdateSuccessfully_WhenEmailIsChangedAndNotTaken() {
        User existing = users.get(1L);
        String newEmail = "new@email.com";
        when(userRepository.findByEmail(existing.getEmail())).thenReturn(Optional.of(existing));
        when(userRepository.findByEmail(newEmail)).thenReturn(Optional.empty());

        userService.updateUser(existing.getEmail(), newEmail, "updatedName");

        verify(userRepository).update(existing.getEmail(), newEmail, "updatedName", null);
    }

    @Test
    void updateUser_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        String invalidEmail = "invalid@email.com";
        when(userRepository.findByEmail(invalidEmail)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> userService.updateUser(invalidEmail, "new@email.com", "name"));

        verify(userRepository, never()).update(anyString(), anyString(), anyString(), any());
    }

    @Test
    void updateUser_ShouldThrowDuplicateEmailException_WhenNewEmailIsTaken() {
        //Arrange
        User existing = users.get(1L);
        User otherUser = users.get(2L);
        String existingEmail = existing.getEmail();
        String otherEmail = otherUser.getEmail();
        when(userRepository.findByEmail(existing.getEmail())).thenReturn(Optional.of(existing));
        when(userRepository.findByEmail(otherUser.getEmail())).thenReturn(Optional.of(otherUser));

        assertThrows(DuplicateEmailException.class,
                () -> userService.updateUser(existingEmail, otherEmail, "name"));

        verify(userRepository, never()).update(anyString(), anyString(), anyString(), any());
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

        verify(userRepository).update(existing.getEmail(), null, null, encodedNewPassword);
    }

    @Test
    void changePassword_ShouldThrowIncorrectPasswordException_WhenCurrentPasswordIsWrong() {
        User existing = users.get(1L);
        String existingEmail = existing.getEmail();
        when(userRepository.findByEmail(existing.getEmail())).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches("wrongPassword", existing.getPassword())).thenReturn(false);

        assertThrows(IncorrectPasswordException.class,
                () -> userService.changePassword(existingEmail, "wrongPassword", "newPassword"));

        verify(userRepository, never()).update(anyString(), any(), any(), any());
    }

    @Test
    void changePassword_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        String invalidEmail = "invalid@email.com";
        when(userRepository.findByEmail(invalidEmail)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> userService.changePassword(invalidEmail, "currentPassword", "newPassword"));

        verify(userRepository, never()).update(anyString(), any(), any(), any());
    }
}