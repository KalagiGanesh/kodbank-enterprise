package com.kod.banking.repository;

import com.kod.banking.entity.KodUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface KodUserRepository extends JpaRepository<KodUser, Long> {
    Optional<KodUser> findByUsername(String username);
    Optional<KodUser> findByEmail(String email);
    Boolean existsByUsername(String username);
    Boolean existsByEmail(String email);
}