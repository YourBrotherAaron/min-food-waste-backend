package net.barnowlstudio.food_waste_backend.persistence.database;

import jakarta.persistence.LockModeType;
import net.barnowlstudio.food_waste_backend.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface UserDBRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByEmail(String email);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = "INSERT INTO users (email) VALUES (:email) ON CONFLICT (email) DO NOTHING", nativeQuery = true)
    void createIfNew(@Param("email") String email);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from UserEntity u where u.email = :email and u.emailVerifiedAt is null and u.password is null")
    void deleteUnfinishedByEmail(@Param("email") String email);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            delete from UserEntity u
            where u.emailVerifiedAt is null and u.password is null
              and not exists (
                  select t.id from EmailVerificationTokenEntity t where t.userId = u.id and t.expiresAt >= :cutoff)
            """)
    int deleteUnfinishedWithoutLinkSince(@Param("cutoff") Instant cutoff);

    // One statement: the database deletes the plans, favourites, taste and tokens (ON DELETE CASCADE)
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from UserEntity u where u.id = :id")
    void deleteUserById(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from UserEntity u where u.id = :id")
    Optional<UserEntity> findByIdForUpdate(@Param("id") Long id);
}
