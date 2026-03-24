//package net.barnowlstudio.food_waste_backend.business.impl;
//
//import net.barnowlstudio.food_waste_backend.Exceptions.DuplicateEmailException;
//import net.barnowlstudio.food_waste_backend.dto.response.user.CreateUserResponse;
//import net.barnowlstudio.food_waste_backend.persistence.entity.UserEntity;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.security.crypto.password.PasswordEncoder;
//
//import java.util.HashMap;
//import java.util.Map;
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//public class UserServiceTest {
//    @Mock
//    private IUserRepository userRepository;
//    @InjectMocks
//    private UserService userService;
//
//    @Mock
//    private PasswordEncoder passwordEncoder;
//
//    private HashMap<Long, UserEntity> users;
//
//    @BeforeEach
//    void setUp() {
//        users = new HashMap<>(Map.of(
//                1L, UserEntity.builder()
//                        .id(1L)
//                        .email("user@email.com")
//                        .name("user1")
//                        .password("password123")
//                        .build(),
//                2L, UserEntity.builder()
//                        .id(2L)
//                        .email("user2@email.com")
//                        .name("user2")
//                        .password("password123")
//                        .build()
//        ));
//    }
//
//    @Test
//    void createUser_ShouldReturnCreateUserResponse() {
//        // Arrange
//        UserEntity userEntity = UserEntity.builder()
//                .email("testEmail@gmail.com")
//                .name("testUser")
//                .password("password")
//                .build();
//
//        UserEntity saved = UserEntity.builder()
//                .id(1L)
//                .email("testEmail@gmail.com")
//                .name("testUser")
//                .password("encodedPassword")
//                .build();
//
//        when(userRepository.findByEmail("testEmail@gmail.com"))
//                .thenReturn(Optional.empty());
//
//        when(passwordEncoder.encode(userEntity.getPassword()))
//                .thenReturn("encodedPassword");
//
//        when(userRepository.save(userEntity))
//                .thenReturn(saved);
//
//        // Act
//        CreateUserResponse response = userService.createUser(userEntity);
//
//        // Assert
//        assertNotNull(response);
//
//        assertEquals(saved.getId(), response.getId());
//        assertEquals(saved.getEmail(), response.getEmail());
//        assertEquals("encodedPassword", saved.getPassword());
//    }
//
//    @Test
//    void createUser_ShouldReturnDuplicateEmailException() {
//        // Arrange
//        UserEntity existingUser = users.get(1L);
//
//        UserEntity newUser = UserEntity.builder()
//                .email(existingUser.getEmail())
//                .name(existingUser.getName())
//                .password(existingUser.getPassword())
//                .build();
//
//        when(userRepository.findByEmail(newUser.getEmail()))
//                .thenReturn(Optional.of(existingUser));
//
//        // Act + Assert
//        assertThrows(DuplicateEmailException.class, () -> {
//            userService.createUser(newUser);
//        });
//
//        verify(userRepository, never()).save(newUser);
//        verify(passwordEncoder, never()).encode(newUser.getPassword());
//    }
//
//    @Test
//    void findById_ShouldReturnGetUserByIdResponse(){
//        // Arrange
//        // Act
//        // Assert
//        assertTrue(true);
//    }
//}
