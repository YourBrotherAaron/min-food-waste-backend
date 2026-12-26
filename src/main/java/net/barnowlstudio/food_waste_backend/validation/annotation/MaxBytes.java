package net.barnowlstudio.food_waste_backend.validation.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import net.barnowlstudio.food_waste_backend.validation.validator.MaxBytesValidator;

import java.lang.annotation.*;

/** Limits the size of a text in UTF-8, where accents and emoji take more than one byte. */
@Documented
@Constraint(validatedBy = MaxBytesValidator.class)
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface MaxBytes {
    /** BCrypt can't hash passwords longer than this. */
    int BCRYPT_LIMIT = 72;

    int value();

    String message() default "Text is too long";

    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
