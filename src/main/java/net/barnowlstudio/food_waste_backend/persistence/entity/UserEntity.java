package net.barnowlstudio.food_waste_backend.persistence.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
//@Entity
//@Table(name = "users")
public class UserEntity {
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    @Column(nullable = false)
//    @JdbcTypeCode(SqlTypes.BIGINT)
    private Long id;

    @NotBlank
//    @Column(nullable = false)
    private String email;

    @NotBlank
//    @Column(nullable = false)
    private String name;

    @NotBlank
//    @Column(nullable = false)
    private String password;
}
