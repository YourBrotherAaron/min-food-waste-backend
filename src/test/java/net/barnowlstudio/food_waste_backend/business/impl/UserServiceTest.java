package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.Exceptions.DuplicateEmailException;
import net.barnowlstudio.food_waste_backend.Exceptions.IncorrectPasswordException;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.domain.ChangePassword;
import net.barnowlstudio.food_waste_backend.domain.UpdateUser;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.dto.response.user.CreateUserResponse;
import net.barnowlstudio.food_waste_backend.dto.response.user.GetUserByIdResponse;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import net.bytebuddy.pool.TypePool;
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
    private UserService userService;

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

    // --- CREATE USER ---

    @Test
    void createUser_ShouldReturnCreateUserResponse() {
        // Arrange
        User user = User.builder()
                .email("testEmail@gmail.com")
                .name("testUser")
                .password("password")
                .build();

        User saved = User.builder()
                .id(1L)
                .email("testEmail@gmail.com")
                .name("testUser")
                .password("encodedPassword")
                .build();

        when(userRepository.findByEmail("testEmail@gmail.com"))
                .thenReturn(Optional.empty());

        when(userRepository.save(user))
                .thenReturn(saved);

        // Act
        CreateUserResponse response = userService.createUser(user);

        // Assert
        assertNotNull(response);
        assertEquals(saved.getId(), response.getId());
        assertEquals(saved.getEmail(), response.getEmail());

        verify(userRepository).findByEmail("testEmail@gmail.com");
        verify(userRepository).save(user);
    }

    @Test
    void createUser_ShouldThrowDuplicateEmailException_WhenEmailIsTaken() {
        // Arrange
        User existingUser = users.get(1L);

        User newUser = User.builder()
                .email(existingUser.getEmail())
                .name("new user")
                .password("newPassword123")
                .build();

        when(userRepository.findByEmail(newUser.getEmail()))
                .thenReturn(Optional.of(existingUser));

        // Act + Assert
        assertThrows(DuplicateEmailException.class, () -> userService.createUser(newUser));

        verify(userRepository).findByEmail(newUser.getEmail());
        verify(userRepository, never()).save(any(User.class));
    }

    // --- GET USER BY ID ---

    @Test
    void getUserById_ShouldReturnGetUserByIdResponse_WithAllFields() {
        // Arrange
        User existing = users.get(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        // Act
        GetUserByIdResponse response = userService.getUserById(1L);

        // Assert
        assertNotNull(response);
        assertEquals(existing.getId(), response.getId());
        assertEquals(existing.getEmail(), response.getEmail());
        assertEquals(existing.getName(), response.getName());

        verify(userRepository).findById(1L);
    }

    @Test
    void getUserById_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        // Arrange
        when(userRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(UserNotFoundException.class, () -> userService.getUserById(999L));

        verify(userRepository).findById(999L);
    }

    // --- UPDATE USER ---

    @Test
    void updateUser_ShouldUpdateSuccessfully_WhenEmailIsUnchanged() {
        // Arrange
        User existing = users.get(1L);
        UpdateUser request = UpdateUser.builder()
                .id(1L)
                .email(existing.getEmail())
                .name("updatedName")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        // Act
        userService.updateUser(request);

        // Assert
        verify(userRepository).update(User.builder()
                .id(request.getId())
                .email(request.getEmail())
                .name(request.getName())
                .password(existing.getPassword())
                .build());
    }

    @Test
    void updateUser_ShouldUpdateSuccessfully_WhenEmailIsChangedAndNotTaken() {
        // Arrange
        User existing = users.get(1L);
        UpdateUser request = UpdateUser.builder()
                .id(1L)
                .email("newEmail")
                .name("updatedName")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.findByEmail("newEmail")).thenReturn(Optional.empty());

        // Act
        userService.updateUser(request);

        // Assert
        verify(userRepository).update(User.builder()
                .id(existing.getId())
                .email(request.getEmail())
                .name(request.getName())
                .password(existing.getPassword())
                .build());
    }

    @Test
    void updateUser_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        // Arrange
        UpdateUser request = UpdateUser.builder()
                .id(999L)
                .email("email@email.com")
                .name("name")
                .build();

        when(userRepository.findById(999L)).thenReturn(Optional.empty());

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
                .id(1L)
                .email(otherUser.getEmail())
                .name("name")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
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
                .id(1L)
                .currentPassword(existing.getPassword())
                .newPassword("newPassword")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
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
                .id(1L)
                .currentPassword("wrongPassword")
                .newPassword("newPassword")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches(request.getCurrentPassword(), existing.getPassword())).thenReturn(false);

        // Act + Assert
        assertThrows(IncorrectPasswordException.class, () -> userService.changePassword(request));
        verify(userRepository, never()).update(any(User.class));
    }

    @Test
    void changePassword_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        // Arrange
        ChangePassword request = ChangePassword.builder()
                .id(999L)
                .currentPassword("currentPassword")
                .newPassword("newPassword")
                .build();

        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // Arrange + Assert
        assertThrows(UserNotFoundException.class, () -> userService.changePassword(request));
        verify(userRepository, never()).update(any(User.class));
    }
}