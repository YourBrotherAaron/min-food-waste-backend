package net.barnowlstudio.food_waste_backend.domain;

import lombok.*;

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
