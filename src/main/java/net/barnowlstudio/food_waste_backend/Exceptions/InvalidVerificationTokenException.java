package net.barnowlstudio.food_waste_backend.Exceptions;

public class InvalidVerificationTokenException extends RuntimeException {
    public InvalidVerificationTokenException() {
        super("This link is invalid or has expired");
    }
}
