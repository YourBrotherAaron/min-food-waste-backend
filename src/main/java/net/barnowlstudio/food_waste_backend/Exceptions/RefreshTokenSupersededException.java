package net.barnowlstudio.food_waste_backend.Exceptions;

/** Another request replaced this refresh token moments ago, usually a second tab. The session itself is fine. */
public class RefreshTokenSupersededException extends RuntimeException {
    public RefreshTokenSupersededException() {
        super("Refresh token was just replaced, try again with the new one");
    }
}
