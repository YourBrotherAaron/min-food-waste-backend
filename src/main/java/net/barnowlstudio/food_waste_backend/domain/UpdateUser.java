package net.barnowlstudio.food_waste_backend.domain;

import lombok.*;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode
public class UpdateUser {
    private Long id;
    private String email;
    private String name;
}
