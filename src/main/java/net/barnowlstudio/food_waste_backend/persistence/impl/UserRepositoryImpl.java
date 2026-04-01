package net.barnowlstudio.food_waste_backend.persistence.impl;

import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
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
    public User update(User user) {
        UserEntity existing = userDBRepository.findById(user.getId())
                .orElseThrow(() -> UserNotFoundException.byId(user.getId()));

        existing.setEmail(user.getEmail());
        existing.setName(user.getName());

        if (user.getPassword() != null) {
            existing.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        UserEntity updated = userDBRepository.save(existing);
        return mapToDomain(updated);
    }

    @Override
    public Optional<User> findById(Long id) {
        Optional<UserEntity> foundUser = userDBRepository.findById(id);
        return foundUser.map(this::mapToDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        Optional<UserEntity> foundUser = userDBRepository.findByEmail(email);
        return foundUser.map(this::mapToDomain);
    }

    private User mapToDomain(UserEntity userEntity) {
        return User.builder()
                .id(userEntity.getId())
                .email(userEntity.getEmail())
                .name(userEntity.getName())
                .password(userEntity.getPassword())
                .build();
    }
}
