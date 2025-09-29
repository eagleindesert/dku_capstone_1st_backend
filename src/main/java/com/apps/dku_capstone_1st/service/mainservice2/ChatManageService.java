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
    public ChatSession createOrGetSession(String sessionId, String fileName, String PK_ReportFromVT,
            String PK_ReportFromLLM) {
        Optional<ChatSession> existingSession = chatSessionRepository.findBySessionId(sessionId);

        if (existingSession.isPresent()) {
            logger.debug("기존 세션 반환: {}", sessionId);
            return existingSession.get();
        }

        ChatSession newSession = new ChatSession(sessionId, fileName, PK_ReportFromVT, PK_ReportFromLLM);
        ChatSession savedSession = chatSessionRepository.save(newSession);
        logger.info("새 채팅 세션 생성: {}", sessionId);

        return savedSession;
    }

    /**
     * 메시지 추가 - MongoDB의 $push 연산 사용 (원자적 연산!)
     */
    public void addMessage(String sessionId, String sender, String content, String messageType) {
        try {
            // 먼저 현재 세션을 조회하여 messageIdCounter를 가져온다
            Query findQuery = new Query(Criteria.where("sessionId").is(sessionId));
            ChatSession existingSession = mongoTemplate.findOne(findQuery, ChatSession.class);
            
            if (existingSession == null) {
                throw new RuntimeException("세션을 찾을 수 없습니다: " + sessionId);
            }
            
            // messageIdCounter 증가 및 새 메시지 생성
            Long nextMessageId = (existingSession.getMessageIdCounter() != null ? 
                existingSession.getMessageIdCounter() : 0L) + 1L;
            
            ChatMessage message = new ChatMessage(sender, content, messageType);
            // setter를 사용하여 messageId 설정
            message.setMessageId(nextMessageId);

            // MongoDB의 atomic 연산으로 messageIdCounter와 메시지 동시 업데이트
            Query query = new Query(Criteria.where("sessionId").is(sessionId));
            Update update = new Update()
                    .push("messages", message)
                    .set("lastMessageAt", LocalDateTime.now())
                    .set("messageIdCounter", nextMessageId); // 카운터도 업데이트

            mongoTemplate.updateFirst(query, update, ChatSession.class);

            logger.debug("메시지 추가 완료 - 세션: {}, 발신자: {}, messageId: {}", sessionId, sender, nextMessageId);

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

    /**
     * sessionId로 해당 세션의 pk_report_from_vt를 조회 (DAO 방식)
     * 
     * @param sessionId 세션 ID (_id 역할)
     * @return pk_report_from_vt 또는 null (세션이 없거나 pk_report_from_vt가 없는 경우)
     */
    public String getPKReportFromVTBySessionId(String sessionId) {
        try {
            // MongoDB 쿼리로 직접 pk_report_from_vt 필드만 조회하여 성능 최적화
            Query query = new Query(Criteria.where("_id").is(sessionId));
            query.fields().include("pk_report_from_vt");
            
            // Document로 직접 조회하여 null 처리 안전성 보장
            org.bson.Document document = mongoTemplate.findOne(query, org.bson.Document.class, "chat_sessions");

            // 디버깅
            // logger.debug("테스트 - doc: {}", document);
            // System.out.println("테스트 - doc: " + document);

            if (document != null) {
                String pkReportFromVT = document.getString("pk_report_from_vt");

                logger.debug("pk_report_from_vt 조회 성공 - sessionId: {}, pk_report_from_vt: {}", 
                           sessionId, pkReportFromVT);
                
                return pkReportFromVT;
            } else {
                logger.warn("세션을 찾을 수 없음 - sessionId: {}", sessionId);
                return null;
            }
            
        } catch (Exception e) {
            logger.error("pk_report_from_vt 조회 중 오류 발생 - sessionId: {}, 오류: {}", 
                        sessionId, e.getMessage(), e);
            return null;
        }
    }

    public void saveChat(String date, String from, String text, String sessionId) {
        if (sessionId != null) {
            addMessage(sessionId, from, text, "text");
        }
        // sessionId가 null인 경우는 기존 방식으로 처리하지 않고 무시
        // 새로운 세션 기반 시스템으로 완전 전환
    }
}
