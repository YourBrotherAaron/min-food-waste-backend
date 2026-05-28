package net.barnowlstudio.food_waste_backend.Exceptions;

public class IncorrectPasswordException extends RuntimeException {

    public IncorrectPasswordException() {
        super("The password entered is incorrect. Please try again");
    }
}
