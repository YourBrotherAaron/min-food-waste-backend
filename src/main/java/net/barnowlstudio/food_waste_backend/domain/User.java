package net.barnowlstudio.food_waste_backend.domain;

import jakarta.validation.constraints.NotEmpty;
import lombok.*;
import net.barnowlstudio.food_waste_backend.config.security.PasswordConfig;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode
public class User {
    private Long id;
    private String email;
    private String name;
    private String password;
}
