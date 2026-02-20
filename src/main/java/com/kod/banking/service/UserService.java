package com.kod.banking.service;

import com.kod.banking.dto.UserResponseDto;
import com.kod.banking.entity.KodUser;
import com.kod.banking.repository.KodUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private KodUserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Optional<KodUser> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<KodUser> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public Boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public KodUser saveUser(KodUser user) {
        // Encode the password before saving
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }
    
    public Optional<KodUser> saveUserSafely(KodUser user) {
        try {
            // Encode the password before saving
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            KodUser savedUser = userRepository.save(user);
            return Optional.of(savedUser);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            // Return empty if there's a constraint violation
            return Optional.empty();
        }
    }

    public Optional<KodUser> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<KodUser> updateUserBalance(Long userId, Double newBalance) {
        Optional<KodUser> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            KodUser user = userOpt.get();
            user.setBalance(newBalance);
            return Optional.of(userRepository.save(user));
        }
        return Optional.empty();
    }
    
    public Optional<UserResponseDto> getUserResponseById(Long id) {
        return userRepository.findById(id)
                .map(this::convertToDto);
    }
    
    public Optional<UserResponseDto> getUserResponseByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(this::convertToDto);
    }
    
    private UserResponseDto convertToDto(KodUser user) {
        return new UserResponseDto(
                user.getUid(),
                user.getUsername(),
                user.getEmail(),
                user.getBalance(),
                user.getPhone(),
                user.getRole()
        );
    }
}