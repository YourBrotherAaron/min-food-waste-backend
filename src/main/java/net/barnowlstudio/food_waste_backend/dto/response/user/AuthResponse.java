package net.barnowlstudio.food_waste_backend.dto.response.user;

import net.barnowlstudio.food_waste_backend.domain.Units;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    private Long id;
    private String name;
    private String email;
    private Units units;
}
