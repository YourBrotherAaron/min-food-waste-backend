package net.barnowlstudio.food_waste_backend.Exceptions;

/** Only thrown after a correct password, so it tells a stranger nothing about the account. */
public class EmailNotVerifiedException extends RuntimeException {
    public EmailNotVerifiedException() {
        super("Confirm your email address first");
    }
}
