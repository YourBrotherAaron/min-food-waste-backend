package net.barnowlstudio.food_waste_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.barnowlstudio.food_waste_backend.validation.annotation.FieldMatch;
import net.barnowlstudio.food_waste_backend.validation.annotation.MaxBytes;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldMatch(first = "newPassword", second = "confirmNewPassword", message = "Passwords must match")
public class ChangePasswordRequest {

    @NotBlank(message = "Current password is required")
    private String currentPassword;

    @NotBlank(message = "New password is required")
    @Size(min = 6, message = "New password must be at least 6 characters long")
    @MaxBytes(value = MaxBytes.BCRYPT_LIMIT, message = "New password is too long")
    private String newPassword;

    @NotBlank(message = "Confirm new password is required")
    private String confirmNewPassword;
}
