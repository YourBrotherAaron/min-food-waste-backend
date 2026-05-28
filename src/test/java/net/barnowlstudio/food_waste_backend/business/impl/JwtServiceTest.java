package net.barnowlstudio.food_waste_backend.business.impl;

import io.jsonwebtoken.JwtException;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.domain.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {
    private JwtService jwtService;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();

        ReflectionTestUtils.setField(
                jwtService,
                "secret",
                "this-is-a-test-secret-key-that-is-long-enough-123456"
        );

        ReflectionTestUtils.setField(
                jwtService,
                "jwtExpiration",
                3600000L
        );

        userDetails = new UserPrincipal(
                User.builder()
                        .id(1L)
                        .name("test")
                        .email("test@email.com")
                        .password("hashedPassword")
                        .build()
        );
    }

    @Test
    void generateToken_ShouldCreateTokenContainingUsername() {
        // Act
        String token = jwtService.generateToken(userDetails);

        // Assert
        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals("test@email.com", jwtService.extractUsername(token));
    }

    @Test
    void extractUsername_ShouldReturnUsernameFromToken() {
        // Arrange
        String token = jwtService.generateToken(userDetails);

        // Act
        String username = jwtService.extractUsername(token);

        // Assert
        assertEquals("test@email.com", username);
    }

    @Test
    void extractUsername_ShouldThrowJwtException_WhenTokenIsExpired() {
        // Arrange
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", -1000L);

        String expiredToken = jwtService.generateToken(userDetails);

        // Act + Assert
        assertThrows(JwtException.class, () -> jwtService.extractUsername(expiredToken));
    }

    @Test
    void isTokenValid_ShouldReturnTrue_WhenTokenBelongsToUserAndIsNotExpired() {
        // Arrange
        String token = jwtService.generateToken(userDetails);

        // Act
        boolean result = jwtService.isTokenValid(token, userDetails);

        // Assert
        assertTrue(result);
    }

    @Test
    void isTokenValid_ShouldReturnFalse_WhenTokenBelongsToDifferentUser() {
        // Arrange
        String token = jwtService.generateToken(userDetails);

        UserDetails otherUser = new UserPrincipal(
                User.builder()
                        .id(2L)
                        .name("other")
                        .email("other@email.com")
                        .password("password")
                        .build()
        );

        // Act
        boolean result = jwtService.isTokenValid(token, otherUser);

        // Assert
        assertFalse(result);
    }

    @Test
    void isTokenValid_ShouldReturnFalse_WhenTokenIsExpired() {
        // Arrange
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", -1000L);

        String expiredToken = jwtService.generateToken(userDetails);

        // Act
        boolean result = jwtService.isTokenValid(expiredToken, userDetails);

        // Assert
        assertFalse(result);
    }

    @Test
    void isTokenValid_ShouldReturnFalse_WhenTokenIsMalformed() {
        // Arrange
        String malformedToken = "not-a-valid-jwt";

        // Act
        boolean result = jwtService.isTokenValid(malformedToken, userDetails);

        // Assert
        assertFalse(result);
    }

    @Test
    void isTokenValid_ShouldReturnFalse_WhenTokenIsNull() {
        // Act
        boolean result = jwtService.isTokenValid(null, userDetails);

        // Assert
        assertFalse(result);
    }

    @Test
    void isTokenValid_ShouldReturnFalse_WhenTokenIsEmpty() {
        // Act
        boolean result = jwtService.isTokenValid("", userDetails);

        // Assert
        assertFalse(result);
    }

    @Test
    void isTokenValid_ShouldReturnFalse_WhenTokenWasSignedWithDifferentSecret() {
        // Arrange
        JwtService otherJwtService = new JwtService();

        ReflectionTestUtils.setField(
                otherJwtService,
                "secret",
                "this-is-a-different-secret-key-that-is-long-enough-123456"
        );

        ReflectionTestUtils.setField(
                otherJwtService,
                "jwtExpiration",
                3600000L
        );

        String tokenSignedWithOtherSecret = otherJwtService.generateToken(userDetails);

        // Act
        boolean result = jwtService.isTokenValid(tokenSignedWithOtherSecret, userDetails);

        // Assert
        assertFalse(result);
    }

}
