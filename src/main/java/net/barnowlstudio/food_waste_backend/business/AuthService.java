package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.dto.response.user.AuthResponse;

public interface AuthService {
    AuthResponse register(User request);
    AuthResponse login(User request);
}
