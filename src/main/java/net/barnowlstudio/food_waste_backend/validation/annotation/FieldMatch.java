package net.barnowlstudio.food_waste_backend.validation.annotation;

import net.barnowlstudio.food_waste_backend.validation.validator.FieldMatchValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = FieldMatchValidator.class)
@Target(ElementType.TYPE)                 // class-level
@Retention(RetentionPolicy.RUNTIME)
public @interface FieldMatch {

    String message() default "Fields do not match";

    // field names on the target class
    String first();
    String second();

    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}