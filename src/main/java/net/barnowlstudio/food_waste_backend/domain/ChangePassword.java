package net.barnowlstudio.food_waste_backend.domain;

import lombok.*;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode
public class ChangePassword {
    private Long id;
    private String currentPassword;
    private String newPassword;
}
