package com.kod.banking.service;

import com.kod.banking.entity.UserToken;
import com.kod.banking.repository.UserTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import java.util.stream.Collectors;

@Service
public class TokenService {

    @Autowired
    private UserTokenRepository tokenRepository;

    public UserToken saveToken(String token, Long uid) {
        // Calculate expiry time (same as JWT expiration)
        LocalDateTime expiry = LocalDateTime.now().plusHours(1); // 1 hour
        
        UserToken userToken = new UserToken(token, uid, expiry);
        return tokenRepository.save(userToken);
    }

    public Optional<UserToken> findByToken(String token) {
        return tokenRepository.findByToken(token);
    }

    public void deleteToken(String token) {
        tokenRepository.deleteByToken(token);
    }

    public boolean isTokenValid(String token) {
        Optional<UserToken> tokenOpt = findByToken(token);
        if (tokenOpt.isPresent()) {
            UserToken userToken = tokenOpt.get();
            return userToken.getExpiry().isAfter(LocalDateTime.now());
        }
        return false;
    }
    
    @Scheduled(fixedRate = 300000) // Run every 5 minutes
    public void cleanupExpiredTokens() {
        try {
            LocalDateTime now = LocalDateTime.now();
            List<UserToken> expiredTokens = tokenRepository.findExpiredTokens(now);
            
            for (UserToken expiredToken : expiredTokens) {
                tokenRepository.delete(expiredToken);
            }
        } catch (Exception e) {
            // Log the error but don't crash the application
            // This can happen when the table doesn't exist yet (e.g., first run with H2)
            System.out.println("Error during token cleanup (may be expected on first run): " + e.getMessage());
        }
    }
}