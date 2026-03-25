package net.barnowlstudio.food_waste_backend.business.impl;

import net.barnowlstudio.food_waste_backend.Exceptions.DuplicateEmailException;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.dto.response.user.CreateUserResponse;
import net.barnowlstudio.food_waste_backend.dto.response.user.GetUserByIdResponse;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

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
    void createUser_ShouldThrowDuplicateEmailException() {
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

    @Test
    void getUserById_ShouldReturnGetUserByIdResponse() {
        // Arrange
        User user = users.get(1L);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        // Act
        GetUserByIdResponse response = userService.getUserById(1L);

        // Assert
        assertNotNull(response);
        assertEquals(user.getId(), response.getId());
        assertEquals(user.getEmail(), response.getEmail());
        assertEquals(user.getName(), response.getName());

        verify(userRepository).findById(1L);
    }

    @Test
    void getUserById_ShouldThrowUserNotFoundException() {
        // Arrange
        when(userRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(UserNotFoundException.class, () -> userService.getUserById(999L));

        verify(userRepository).findById(999L);
    }
}