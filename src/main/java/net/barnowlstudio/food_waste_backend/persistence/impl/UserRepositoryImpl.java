package net.barnowlstudio.food_waste_backend.persistence.impl;

import lombok.RequiredArgsConstructor;
import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.mapper.UserMapper;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import net.barnowlstudio.food_waste_backend.persistence.database.UserDBRepository;
import net.barnowlstudio.food_waste_backend.persistence.entity.UserEntity;
import org.springframework.stereotype.Repository;

import java.time.Instant;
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
    public void createIfNew(String email) {
        userDBRepository.createIfNew(email);
    }

    @Override
    public void deleteUnfinishedByEmail(String email) {
        userDBRepository.deleteUnfinishedByEmail(email);
    }

    @Override
    public int deleteUnfinishedWithoutLinkSince(Instant cutoff) {
        return userDBRepository.deleteUnfinishedWithoutLinkSince(cutoff);
    }

    @Override
    public void deleteById(Long id) {
        userDBRepository.deleteUserById(id);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userDBRepository.findByEmail(email)
                .map(userMapper::entityToDomain);
    }

    @Override
    public Optional<User> findById(Long id) {
        return userDBRepository.findById(id)
                .map(userMapper::entityToDomain);
    }

    @Override
    public Optional<User> findByIdForUpdate(Long id) {
        return userDBRepository.findByIdForUpdate(id)
                .map(userMapper::entityToDomain);
    }
}
