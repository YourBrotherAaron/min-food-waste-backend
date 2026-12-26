package net.barnowlstudio.food_waste_backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateUserRequest {
    // Leave out to keep the current one
    @Email(message = "Email must be a valid email address")
    @Size(min = 1, max = 255, message = "Email must be between 1 and 255 characters long")
    private String email;

    @NotBlank(message = "Name is required")
    private String name;

    // Only needed for a different email
    private String currentPassword;
}
