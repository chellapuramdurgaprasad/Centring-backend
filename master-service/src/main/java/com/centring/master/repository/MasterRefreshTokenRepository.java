
package com.centring.master.repository;

import com.centring.master.entity.MasterRefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface MasterRefreshTokenRepository
        extends JpaRepository<MasterRefreshToken, UUID> {

    Optional<MasterRefreshToken> findByTokenHash(String tokenHash);


    @Modifying
    @Query("""
    UPDATE MasterRefreshToken t
    SET t.revokedAt = :now
    WHERE t.tokenHash = :tokenHash
      AND t.revokedAt IS NULL
      AND t.expiresAt > :now
""")
    int revokeIfActive(
            @Param("tokenHash") String tokenHash,
            @Param("now") LocalDateTime now
    );

}
