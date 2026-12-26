package net.barnowlstudio.food_waste_backend.persistence;

import net.barnowlstudio.food_waste_backend.domain.User;

import java.util.Optional;

public interface UserRepository {
    User save(User user);
    /** Creates an account with only an email, unless the address already has one. */
    void createIfNew(String email);
    void deleteUnfinishedByEmail(String email);
    Optional<User> findByEmail(String email);
    Optional<User> findById(Long id);

    /** Also locks the user's row until the transaction ends, so changes to one user's sessions take turns. */
    Optional<User> findByIdForUpdate(Long id);
}
