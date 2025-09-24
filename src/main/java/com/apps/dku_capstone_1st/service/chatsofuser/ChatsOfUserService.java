package com.apps.dku_capstone_1st.service.chatsofuser;

import com.apps.dku_capstone_1st.model.ChatsOfUser;
import com.apps.dku_capstone_1st.repository.ChatsOfUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ChatsOfUserService {

    private static final Logger logger = LoggerFactory.getLogger(ChatsOfUserService.class);

    @Autowired
    private ChatsOfUserRepository chatsOfUserRepository;

    /**
     * 사용자 채팅 세션 저장
     */
    public ChatsOfUser saveUserChatSession(String username, String sessionId, String fileName) {
        try {
            logger.info("새 채팅 세션 저장: {} - {} - {}", username, sessionId, fileName);
            ChatsOfUser chatsOfUser = new ChatsOfUser();
            chatsOfUser.setUsername(username);
            chatsOfUser.setSessionId(sessionId);
            chatsOfUser.setFileName(fileName);
            chatsOfUser.setCreatedAt(java.time.LocalDateTime.now());
            return chatsOfUserRepository.save(chatsOfUser);
        } catch (Exception e) {
            logger.error("사용자 채팅 세션 저장 실패: {}", e.getMessage(), e);
            throw new RuntimeException("채팅 세션 저장 중 오류가 발생했습니다", e);
        }
    }

    /**
     * 사용자의 모든 채팅 세션 조회
     */
    @Transactional(readOnly = true)
    public List<ChatsOfUser> getUserChatSessions(String username) {
        return chatsOfUserRepository.findByUsername(username);
    }

    /**
     * 세션 ID로 채팅 조회
     */
    @Transactional(readOnly = true)
    public Optional<ChatsOfUser> getChatBySessionId(String sessionId) {
        return chatsOfUserRepository.findBySessionId(sessionId);
    }

    /**
     * 사용자의 채팅 세션 개수 조회
     */
    @Transactional(readOnly = true)
    public Long getUserChatCount(String username) {
        return chatsOfUserRepository.countByUsername(username);
    }

    /**
     * 채팅 세션 삭제
     */
    public boolean deleteChatSession(String sessionId) {
        try {
            Optional<ChatsOfUser> userChat = chatsOfUserRepository.findBySessionId(sessionId);
            if (userChat.isPresent()) {
                chatsOfUserRepository.delete(userChat.get());
                logger.info("채팅 세션 삭제 완료: {}", sessionId);
                return true;
            } else {
                logger.warn("삭제할 채팅 세션을 찾을 수 없음: {}", sessionId);
                return false;
            }
        } catch (Exception e) {
            logger.error("채팅 세션 삭제 실패: {}", e.getMessage(), e);
            return false;
        }
    }
}