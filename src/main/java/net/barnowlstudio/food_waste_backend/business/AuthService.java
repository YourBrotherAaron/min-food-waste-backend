package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.domain.AuthSession;

import java.util.Optional;

public interface AuthService {
    AuthSession register(String email, String name, String password);
    AuthSession login(String email, String password);

    /** Empty when the refresh token can't be used: the user has to log in again. */
    Optional<AuthSession> refresh(String refreshToken);
    void logout(String refreshToken);
}
