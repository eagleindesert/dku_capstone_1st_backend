package com.apps.dku_capstone_1st.controller;

import com.apps.dku_capstone_1st.model.User;
import com.apps.dku_capstone_1st.model.ChatsOfUser;
import com.apps.dku_capstone_1st.service.chatsofuser.ChatsOfUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 사용자별 채팅 세션 관리 API
 */
@RestController
@RequestMapping("/api/chats-of-user")
public class ChatsOfUserController {

    private static final Logger logger = LoggerFactory.getLogger(ChatsOfUserController.class);

    @Autowired
    private ChatsOfUserService chatsOfUserService;
    
    @Autowired
    private com.apps.dku_capstone_1st.service.mainservice2.ChatManageService chatManageService;

    /**
     * 현재 로그인한 사용자의 채팅 세션 목록 조회
     */
    @GetMapping("/my-sessions")
    public ResponseEntity<?> getMyChatSessions() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication == null || !authentication.isAuthenticated() || 
                "anonymousUser".equals(authentication.getPrincipal())) {
                return ResponseEntity.status(401).body(Map.of("error", "로그인이 필요합니다."));
            }
            
            User user = (User) authentication.getPrincipal();
            String username = user.getUsername();
            
            List<ChatsOfUser> chatSessions = chatsOfUserService.getUserChatSessions(username);
            Long chatCount = chatsOfUserService.getUserChatCount(username);
            
            return ResponseEntity.ok(Map.of(
                "username", username,
                "totalChats", chatCount,
                "chatSessions", chatSessions
            ));
            
        } catch (Exception e) {
            logger.error("사용자 채팅 세션 조회 오류: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(Map.of("error", "서버 오류가 발생했습니다."));
        }
    }

    /**
     * 특정 세션 ID로 채팅 정보 조회
     */
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<?> getChatBySessionId(@PathVariable String sessionId) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication == null || !authentication.isAuthenticated() || 
                "anonymousUser".equals(authentication.getPrincipal())) {
                return ResponseEntity.status(401).body(Map.of("error", "로그인이 필요합니다."));
            }
            
            User user = (User) authentication.getPrincipal();
            String username = user.getUsername();
            
            var userChat = chatsOfUserService.getChatBySessionId(sessionId);
            
            if (userChat.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("error", "채팅 세션을 찾을 수 없습니다."));
            }
            
            // 본인의 채팅인지 확인
            ChatsOfUser chatOfUser = userChat.get();
            if (!username.equals(chatOfUser.getUsername())) {
                return ResponseEntity.status(403).body(Map.of("error", "접근 권한이 없습니다."));
            }
            
            // 실제 채팅 메시지 조회 (ChatSession에서)
            var chatSession = chatManageService.getSession(sessionId);
            
            if (chatSession.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("error", "채팅 메시지를 찾을 수 없습니다."));
            }
            
            // ChatSession의 messages 리스트만 반환
            return ResponseEntity.ok(Map.of(
                "sessionId", sessionId,
                "messages", chatSession.get().getMessages()
            ));
            
        } catch (Exception e) {
            logger.error("채팅 세션 조회 오류: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(Map.of("error", "서버 오류가 발생했습니다."));
        }
    }

    /**
     * 채팅 세션 삭제
     */
    @DeleteMapping("/session/{sessionId}")
    public ResponseEntity<?> deleteChatSession(@PathVariable String sessionId) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication == null || !authentication.isAuthenticated() || 
                "anonymousUser".equals(authentication.getPrincipal())) {
                return ResponseEntity.status(401).body(Map.of("error", "로그인이 필요합니다."));
            }
            
            User user = (User) authentication.getPrincipal();
            String username = user.getUsername();
            
            var userChat = chatsOfUserService.getChatBySessionId(sessionId);
            
            if (userChat.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("error", "채팅 세션을 찾을 수 없습니다."));
            }
            
            // 본인의 채팅인지 확인
            if (!username.equals(userChat.get().getUsername())) {
                return ResponseEntity.status(403).body(Map.of("error", "삭제 권한이 없습니다."));
            }
            
            boolean deleted = chatsOfUserService.deleteChatSession(sessionId);
            
            if (deleted) {
                return ResponseEntity.ok(Map.of("message", "채팅 세션이 삭제되었습니다."));
            } else {
                return ResponseEntity.status(500).body(Map.of("error", "삭제 중 오류가 발생했습니다."));
            }
            
        } catch (Exception e) {
            logger.error("채팅 세션 삭제 오류: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(Map.of("error", "서버 오류가 발생했습니다."));
        }
    }
}