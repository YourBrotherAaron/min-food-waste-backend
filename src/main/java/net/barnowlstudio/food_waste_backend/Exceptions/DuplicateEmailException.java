package net.barnowlstudio.food_waste_backend.Exceptions;

import lombok.Getter;

@Getter
public class DuplicateEmailException extends RuntimeException {
    private final String email;

    public DuplicateEmailException(String email)
    {
        super("There is already a user with email " + email);
        this.email = email;
    }
}
