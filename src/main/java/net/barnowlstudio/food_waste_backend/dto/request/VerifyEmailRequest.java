package net.barnowlstudio.food_waste_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.barnowlstudio.food_waste_backend.validation.annotation.FieldMatch;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldMatch(first = "password", second = "confirmPassword", message = "Passwords must match")
public class VerifyEmailRequest {
    @NotBlank(message = "Token is required")
    private String token;

    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name is too long")
    private String name;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 72, message = "Password must be between 6 and 72 characters long")
    private String password;

    @NotBlank(message = "Confirm password is required")
    private String confirmPassword;
}
