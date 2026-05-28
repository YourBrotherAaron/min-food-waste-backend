package net.barnowlstudio.food_waste_backend.Exceptions;

import lombok.Getter;

// sources
// https://medium.com/@RoussiAbdelghani/error-handling-in-spring-web-using-rfc-9457-specification-f2cc8398e285
@Getter
public class UserNotFoundException extends RuntimeException {
    private final String email;

    public UserNotFoundException(String email) {
        super("User with email " + email + " not found");
        this.email = email;
    }
}
