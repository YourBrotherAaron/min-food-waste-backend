package net.barnowlstudio.food_waste_backend.Exceptions;

/** The session is over: the user has to log in again. */
public class InvalidRefreshTokenException extends RuntimeException {
    public InvalidRefreshTokenException() {
        super("Refresh token is invalid or expired");
    }
}
