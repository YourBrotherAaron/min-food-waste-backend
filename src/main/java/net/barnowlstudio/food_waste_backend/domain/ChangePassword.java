package net.barnowlstudio.food_waste_backend.domain;

import lombok.*;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode
public class ChangePassword {
    private String email;
    private String currentPassword;
    private String newPassword;
}
