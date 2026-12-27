package net.barnowlstudio.food_waste_backend.dto.response.user;

import net.barnowlstudio.food_waste_backend.domain.Units;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetUserResponse {

    private Long id;
    private String email;
    private String name;
    private Units units;
}
