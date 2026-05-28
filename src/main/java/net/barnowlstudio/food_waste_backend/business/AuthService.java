package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.dto.response.user.AuthResponse;

public interface AuthService {
    AuthResponse register(String email, String name, String password);
    AuthResponse login(String email, String password);
    AuthResponse generateAuthResponse(User user);
}
