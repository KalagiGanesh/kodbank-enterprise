package com.kod.banking.repository;

import com.kod.banking.entity.UserToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserTokenRepository extends JpaRepository<UserToken, Long> {
    Optional<UserToken> findByToken(String token);
    void deleteByToken(String token);
    
    @Query("SELECT ut FROM UserToken ut WHERE ut.expiry < ?1")
    List<UserToken> findExpiredTokens(LocalDateTime expiryTime);
}