package net.barnowlstudio.food_waste_backend.domain;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import net.barnowlstudio.food_waste_backend.config.security.PasswordConfig;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class User {
    private Long id;
    private String email;
    private String name;
    private String password;
}
