package net.barnowlstudio.food_waste_backend.persistence.impl;

import net.barnowlstudio.food_waste_backend.AbstractIntegrationTest;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class UserRepositoryImplTest extends AbstractIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void save_ShouldPersistUser_AndReturnWithGeneratedId() {
        User user = User.builder()
                .email("test@email.com")
                .name("Test User")
                .password("hashedpassword")
                .build();

        User saved = userRepository.save(user);

        assertNotNull(saved.getId());
        assertEquals("test@email.com", saved.getEmail());
        assertEquals("Test User", saved.getName());
        assertEquals("hashedpassword", saved.getPassword());
    }

    @Test
    void save_ShouldUpdateUser_WhenUserWithSameIdAlreadyExists() {
        User original = userRepository.save(User.builder()
                .email("original@email.com")
                .name("Original Name")
                .password("hashedpassword")
                .build());

        User updated = userRepository.save(User.builder()
                .id(original.getId())
                .email("updated@email.com")
                .name("Updated Name")
                .password("hashedpassword")
                .build());

        assertEquals(original.getId(), updated.getId());
        assertEquals("updated@email.com", updated.getEmail());
        assertEquals("Updated Name", updated.getName());
    }

    @Test
    void save_ShouldThrowDataIntegrityViolationException_WhenEmailIsAlreadyTaken() {
        userRepository.save(User.builder()
                .email("taken@email.com")
                .name("First User")
                .password("hashedpassword")
                .build());

        User userToSave = User.builder()
                .email("taken@email.com")
                .name("Second User")
                .password("hashedpassword")
                .build();

        assertThrows(DataIntegrityViolationException.class, () ->
                userRepository.save(userToSave)
        );
    }

    @Test
    void findByEmail_ShouldReturnUser_WithAllFields_WhenUserExists() {
        userRepository.save(User.builder()
                .email("test@email.com")
                .name("Test User")
                .password("hashedpassword")
                .build());

        Optional<User> result = userRepository.findByEmail("test@email.com");

        assertTrue(result.isPresent());
        assertEquals("test@email.com", result.get().getEmail());
        assertEquals("Test User", result.get().getName());
        assertEquals("hashedpassword", result.get().getPassword());
        assertNotNull(result.get().getId());
    }

    @Test
    void findByEmail_ShouldReturnEmpty_WhenUserDoesNotExist() {
        Optional<User> result = userRepository.findByEmail("nonexistent@email.com");

        assertTrue(result.isEmpty());
    }
}
