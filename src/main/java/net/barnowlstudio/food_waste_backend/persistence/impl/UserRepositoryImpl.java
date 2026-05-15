package net.barnowlstudio.food_waste_backend.persistence.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.Exceptions.UserNotFoundException;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.mapper.UserMapper;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.UserDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.entity.UserEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {
    private final UserDBRepository userDBRepository;
    private final UserMapper userMapper;

    @Override
    public User save(User user) {
        UserEntity userToSave = userMapper.domainToEntity(user);

        UserEntity savedUser = userDBRepository.save(userToSave);

        return userMapper.entityToDomain(savedUser);
    }

    @Override
    public User update(String currentEmail, String newEmail, String newName, String newPassword) {
        UserEntity existing = userDBRepository.findByEmail(currentEmail)
                .orElseThrow(() -> UserNotFoundException.byEmail(currentEmail));

        if (newEmail!= null) {
            existing.setEmail(newEmail);
        }
        if (newName != null) {
            existing.setName(newName);
        }
        if (newPassword != null) {
            existing.setPassword(newPassword);
        }

        UserEntity updated = userDBRepository.save(existing);
        return userMapper.entityToDomain(updated);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userDBRepository.findByEmail(email)
                .map(userMapper::entityToDomain);
    }
}
