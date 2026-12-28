package net.barnowlstudio.food_waste_backend.persistence;

import net.barnowlstudio.food_waste_backend.domain.User;

import java.time.Instant;
import java.util.Optional;

public interface UserRepository {
    User save(User user);
    /** Creates an account with only an email, unless the address already has one. */
    void createIfNew(String email);
    void deleteUnfinishedByEmail(String email);
    /** Deletes sign-ups that were never confirmed and have no link that expired after this moment. */
    int deleteUnfinishedWithoutLinkSince(Instant cutoff);
    /** Everything that belongs to the user goes with it. */
    void deleteById(Long id);
    Optional<User> findByEmail(String email);
    Optional<User> findById(Long id);

    /** Also locks the user's row until the transaction ends, so changes to one user's sessions take turns. */
    Optional<User> findByIdForUpdate(Long id);
}
