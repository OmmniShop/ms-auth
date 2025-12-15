package com.omnishop.msauth.infrastructure.persistence;

import com.omnishop.msauth.domain.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByRefreshToken(String refreshToken);

    void deleteByUserId(UUID userId);

    void deleteByRefreshToken(String token);

    void deleteAllByUserId(UUID userId);

    @Modifying
    @Query("UPDATE RefreshToken t SET t.valid = false WHERE t.userId = :userId")
    void invalidateAllByUserId(UUID userId);
}


