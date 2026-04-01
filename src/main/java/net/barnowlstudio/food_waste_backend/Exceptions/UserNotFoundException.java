package net.barnowlstudio.food_waste_backend.Exceptions;

import lombok.Getter;

// sources
// https://medium.com/@RoussiAbdelghani/error-handling-in-spring-web-using-rfc-9457-specification-f2cc8398e285
@Getter
public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(String message) {
        super(message);
    }

    public static UserNotFoundException byEmail(String email) {
        return new UserNotFoundException("User with email " + email + " not found");
    }

    public static UserNotFoundException byId(Long id) {
        return new UserNotFoundException("User with id " + id + " not found");
    }
}
