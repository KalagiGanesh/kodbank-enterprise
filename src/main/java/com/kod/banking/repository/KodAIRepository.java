package com.kod.banking.repository;

import com.kod.banking.entity.KodAIMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KodAIRepository extends JpaRepository<KodAIMessage, Long> {
    
    List<KodAIMessage> findByUserIdOrderByTimestampAsc(Long userId);
    
    @Query("SELECT km FROM KodAIMessage km WHERE km.userId = :userId ORDER BY km.timestamp DESC")
    Page<KodAIMessage> findLatestByUserId(Long userId, Pageable pageable);
    
    void deleteByUserId(Long userId);
    
    long countByUserId(Long userId);
}