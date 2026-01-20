package com.campusconnect.repository;

import com.campusconnect.model.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    
    Optional<PasswordResetToken> findByToken(String token);
    
    Optional<PasswordResetToken> findByUserId(Long userId);
    
    Optional<PasswordResetToken> findByEmail(String email);
    
    // Find valid token
    @Query("SELECT t FROM PasswordResetToken t WHERE t.token = :token " +
           "AND t.isUsed = false AND t.expiresAt > :now")
    Optional<PasswordResetToken> findValidToken(@Param("token") String token,
                                                 @Param("now") LocalDateTime now);
    
    // Delete expired tokens
    @Modifying
    @Query("DELETE FROM PasswordResetToken t WHERE t.expiresAt < :now OR t.isUsed = true")
    int deleteExpiredTokens(@Param("now") LocalDateTime now);
    
    // Delete tokens by user
    void deleteByUserId(Long userId);
    
    // Check if user has valid token
    boolean existsByUserIdAndIsUsedFalseAndExpiresAtAfter(Long userId, LocalDateTime now);
}
