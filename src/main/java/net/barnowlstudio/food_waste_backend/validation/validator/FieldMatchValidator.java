package net.barnowlstudio.food_waste_backend.validation.validator;

import net.barnowlstudio.food_waste_backend.validation.annotation.FieldMatch;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.lang.reflect.Field;
import java.util.Objects;

public class FieldMatchValidator implements ConstraintValidator<FieldMatch, Object> {

    private String first;
    private String second;
    private String message;

    @Override
    public void initialize(FieldMatch constraintAnnotation) {
        this.first = constraintAnnotation.first();
        this.second = constraintAnnotation.second();
        this.message = constraintAnnotation.message();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) return true;

        try {
            Field firstField = value.getClass().getDeclaredField(first);
            Field secondField = value.getClass().getDeclaredField(second);

            firstField.setAccessible(true);
            secondField.setAccessible(true);

            Object firstValue = firstField.get(value);
            Object secondValue = secondField.get(value);

            // Let @NotBlank / @NotNull handle missing fields; only compare when both exist
            if (firstValue == null && secondValue == null) return true;

            boolean matches = Objects.equals(firstValue, secondValue);
            if (!matches) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(message)
                        .addPropertyNode(second) // attach error to confirm field match value
                        .addConstraintViolation();
            }

            return matches;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // Misconfiguration (wrong field name). Prefer failing closed:
            return false;
        }
    }
}
