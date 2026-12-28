package net.barnowlstudio.food_waste_backend.persistence.database;

import net.barnowlstudio.food_waste_backend.persistence.entity.EmailVerificationTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface EmailVerificationTokenDBRepository extends JpaRepository<EmailVerificationTokenEntity, Long> {

    Optional<EmailVerificationTokenEntity> findByTokenHash(String tokenHash);

    // One statement, so two requests at the same moment can't both insert a link
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = """
            INSERT INTO email_verification_tokens (user_id, email, token_hash, expires_at)
            VALUES (:userId, :email, :tokenHash, :expiresAt)
            ON CONFLICT (user_id) DO UPDATE
                SET email = EXCLUDED.email, token_hash = EXCLUDED.token_hash, expires_at = EXCLUDED.expires_at
            """, nativeQuery = true)
    void replaceForUser(
            @Param("userId") Long userId,
            @Param("email") String email,
            @Param("tokenHash") String tokenHash,
            @Param("expiresAt") Instant expiresAt
    );

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from EmailVerificationTokenEntity t where t.tokenHash = :tokenHash and t.expiresAt > :now")
    int use(@Param("tokenHash") String tokenHash, @Param("now") Instant now);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from EmailVerificationTokenEntity t where t.userId = :userId")
    void deleteByUserId(@Param("userId") Long userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from EmailVerificationTokenEntity t where t.expiresAt < :cutoff")
    int deleteExpiredBefore(@Param("cutoff") Instant cutoff);
}
