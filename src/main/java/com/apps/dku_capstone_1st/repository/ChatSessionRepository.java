package com.apps.dku_capstone_1st.repository;

import com.apps.dku_capstone_1st.model.ChatSession;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ChatSessionRepository extends MongoRepository<ChatSession, String> {
    
    // sessionId로 직접 조회 - O(1) 성능!
    Optional<ChatSession> findBySessionId(String sessionId);
    
    // 활성 세션 조회
    List<ChatSession> findByStatus(String status);
    
    // 특정 기간 세션 조회
    List<ChatSession> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}
