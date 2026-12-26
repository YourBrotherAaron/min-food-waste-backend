package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.domain.AuthSession;

public interface PasswordResetService {
    /** Does the same for every address as far as the caller can see. Only the inbox shows if there is an account. */
    void requestReset(String email);

    /** Ends all sessions of this user and opens a new one. */
    AuthSession resetPassword(String rawToken, String newPassword);

    void cancelReset(Long userId);
}
