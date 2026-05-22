package net.barnowlstudio.food_waste_backend.persistence.impl;

import net.barnowlstudio.food_waste_backend.AbstractIntegrationTest;
import net.barnowlstudio.food_waste_backend.business.SpoonacularService;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class UserRepositoryImplTest extends AbstractIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private SpoonacularService spoonacularService;

    @Test
    void save_ShouldPersistUser_WhenUserIsValid() {
        User user = User.builder()
                .email("test@email.com")
                .name("Test User")
                .password("hashedpassword")
                .build();

        User saved = userRepository.save(user);

        assertNotNull(saved.getId());
        assertEquals("test@email.com", saved.getEmail());
        assertEquals("Test User", saved.getName());
    }
}
