package com.apps.dku_capstone_1st.repository;

import com.apps.dku_capstone_1st.model.ChatsOfUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatsOfUserRepository extends JpaRepository<ChatsOfUser, Long> {
    
    /**
     * 사용자명으로 채팅 목록 조회
     */
    List<ChatsOfUser> findByUsername(String username);
    
    /**
     * 세션 ID로 채팅 조회
     */
    Optional<ChatsOfUser> findBySessionId(String sessionId);
    
    /**
     * 사용자명과 파일명으로 채팅 조회
     */
    Optional<ChatsOfUser> findByUsernameAndFileName(String username, String fileName);
    
    /**
     * 사용자명으로 채팅 개수 조회
     */
    Long countByUsername(String username);
}