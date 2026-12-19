package com.urlshortner.shortly.Auth.repository;

import com.urlshortner.shortly.Auth.entities.RefreshToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    @Query(value = "SELECT * FROM refresh_tokens WHERE jti = :jti FOR UPDATE", nativeQuery = true)
    Optional<RefreshToken> findByJti(@Param("jti") String jti);
}
