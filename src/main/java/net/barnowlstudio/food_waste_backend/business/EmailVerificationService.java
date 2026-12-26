package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.domain.AuthSession;
import net.barnowlstudio.food_waste_backend.domain.User;

public interface EmailVerificationService {
    /** Does the same for every address as far as the caller can see. Only the inbox shows if there is an account. */
    void requestSignup(String email);

    /** For an account from before email verification: its password is right, but its address isn't confirmed. */
    void sendSignupLink(User user);

    AuthSession completeSignup(String rawToken, String name, String password);

    /** The address only changes once the link in the new inbox is opened. */
    void requestEmailChange(User user, String newEmail);

    void confirmEmailChange(String rawToken);

    void cancelEmailChange(Long userId);
}
