package net.barnowlstudio.food_waste_backend.persistence.impl;

import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.UserDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.entity.UserEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserRepositoryImpl implements UserRepository {
    private final UserDBRepository userDBRepository;
    private final PasswordEncoder passwordEncoder;

    public UserRepositoryImpl(UserDBRepository userDBRepository, PasswordEncoder passwordEncoder) {
        this.userDBRepository = userDBRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User save(User user) {
        UserEntity userToSave = UserEntity.builder()
                .email(user.getEmail())
                .name(user.getName())
                .password(user.getPassword())
                .build();

        userToSave.setPassword(passwordEncoder.encode(user.getPassword()));
        UserEntity savedUser = userDBRepository.save(userToSave);

        return User.builder()
                .id(savedUser.getId())
                .email(savedUser.getEmail())
                .name(savedUser.getName())
                .password(savedUser.getPassword())
                .build();
    }

    @Override
    public Optional<User> findById(Long id) {

        return Optional.empty();
    }

    @Override
    public Optional<UserEntity> findByEmail(String email) {
        return Optional.empty();
    }
}
