package com.apps.dku_capstone_1st.service.mainservice2;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import com.apps.dku_capstone_1st.model.ChatSession;
import com.apps.dku_capstone_1st.model.ChatSession.ChatMessage;
import com.apps.dku_capstone_1st.repository.ChatSessionRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ChatManageService {

    private static final Logger logger = LoggerFactory.getLogger(ChatManageService.class);

    @Autowired
    private ChatSessionRepository chatSessionRepository;
    
    @Autowired
    private MongoTemplate mongoTemplate;

    /**
     * 새로운 채팅 세션 생성 또는 기존 세션 반환
     */
    /* public ChatSession createOrGetSession(String sessionId, String fileName) {
        Optional<ChatSession> existingSession = chatSessionRepository.findBySessionId(sessionId);
        
        if (existingSession.isPresent()) {
            logger.debug("기존 세션 반환: {}", sessionId);
            return existingSession.get();
        }
        
        ChatSession newSession = new ChatSession(sessionId, fileName);
        ChatSession savedSession = chatSessionRepository.save(newSession);
        logger.info("새 채팅 세션 생성: {}", sessionId);
        
        return savedSession;
    } */

    /**
     * 메시지 추가 - MongoDB의 $push 연산 사용 (원자적 연산!)
     */
    public void addMessage(String sessionId, String sender, String content, String messageType) {
        try {
            ChatMessage message = new ChatMessage(sender, content, messageType);
            
            // MongoDB의 atomic $push 연산
            Query query = new Query(Criteria.where("sessionId").is(sessionId));
            Update update = new Update()
                .push("messages", message)
                .set("lastMessageAt", LocalDateTime.now());
                
            mongoTemplate.updateFirst(query, update, ChatSession.class);
            
            logger.debug("메시지 추가 완료 - 세션: {}, 발신자: {}", sessionId, sender);
            
        } catch (Exception e) {
            logger.error("메시지 추가 실패 - 세션: {}, 오류: {}", sessionId, e.getMessage(), e);
            throw new RuntimeException("메시지 추가 실패", e);
        }
    }

    /**
     * 세션 전체 조회 - 한 번의 쿼리로 모든 메시지 가져오기
     */
    public Optional<ChatSession> getSession(String sessionId) {
        return chatSessionRepository.findBySessionId(sessionId);
    }
    
    /**
     * 최근 N개 메시지만 조회 - MongoDB의 slice 사용
     */
    public List<ChatMessage> getRecentMessages(String sessionId, int limit) {
        Query query = new Query(Criteria.where("sessionId").is(sessionId));
        query.fields().slice("messages", -limit); // 배열의 마지막 N개만
        
        ChatSession session = mongoTemplate.findOne(query, ChatSession.class);
        return session != null ? session.getMessages() : List.of();
    }
    
    /**
     * 분석 완료 표시
     */
    public void markAnalysisCompleted(String sessionId, String fileHash) {
        Query query = new Query(Criteria.where("sessionId").is(sessionId));
        Update update = new Update()
            .set("analysisCompleted", true)
            .set("fileHash", fileHash);
            
        mongoTemplate.updateFirst(query, update, ChatSession.class);
        logger.info("분석 완료 표시: {}", sessionId);
    }
    
    /**
     * 세션 상태 업데이트
     */
    public void updateSessionStatus(String sessionId, String status) {
        Query query = new Query(Criteria.where("sessionId").is(sessionId));
        Update update = new Update().set("status", status);
        
        mongoTemplate.updateFirst(query, update, ChatSession.class);
    }
    
    /**
     * 채팅 히스토리를 문자열로 변환 (LLM 컨텍스트용)
     */
    public String getChatHistoryForLLM(String sessionId, int maxMessages) {
        List<ChatMessage> messages = getRecentMessages(sessionId, maxMessages);
        
        StringBuilder context = new StringBuilder();
        for (ChatMessage msg : messages) {
            context.append(String.format("[%s] %s: %s\n", 
                msg.getTimestamp(), msg.getSender(), msg.getContent()));
        }
        
        return context.toString();
    }
    
    /**
     * 모든 활성 세션 조회
     */
    public List<ChatSession> getAllActiveSessions() {
        return chatSessionRepository.findByStatus("active");
    }
    
    /**
     * 세션 삭제
     */
    public boolean deleteSession(String sessionId) {
        try {
            chatSessionRepository.deleteById(sessionId);
            logger.info("세션 삭제 완료: {}", sessionId);
            return true;
        } catch (Exception e) {
            logger.error("세션 삭제 실패: {}", sessionId, e);
            return false;
        }
    }
    
    // 기존 호환성을 위한 메서드들
    public void saveChat(String date, String from, String text) {
        saveChat(date, from, text, null);
    }
    
    public void saveChat(String date, String from, String text, String sessionId) {
        if (sessionId != null) {
            addMessage(sessionId, from, text, "text");
        }
        // sessionId가 null인 경우는 기존 방식으로 처리하지 않고 무시
        // 새로운 세션 기반 시스템으로 완전 전환
    }
}
