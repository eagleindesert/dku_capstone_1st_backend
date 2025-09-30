package com.apps.dku_capstone_1st.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.apps.dku_capstone_1st.service.mainservice2.MainService2;

import java.util.Map;

/**
 * 채팅 기능을 위한 REST API 컨트롤러
 * MongoDB 세션 기반 채팅 시스템과 연동
 */
@RestController
@RequestMapping("/api")
public class MainService2Controller {

    private static final Logger logger = LoggerFactory.getLogger(MainService2Controller.class);
    private final MainService2 mainService2;

    public MainService2Controller(MainService2 mainService2) {
        this.mainService2 = mainService2;
    }

    /**
     * 채팅 메시지 처리 (기존 방식 유지)
     * 
     * @param sessionId      세션 ID 또는 컨텍스트 ID
     * @param message 사용자 메시지
     * @return LLM 응답
     */
    @PostMapping("/chat")
    public ResponseEntity<?> sendMessage(
            @RequestParam("sessionId") String sessionId,
            @RequestParam("message") String message) {

        try {
            logger.info("채팅 요청 - ID: {}, 메시지: {}", sessionId, message);

            String response = mainService2.mainService2Logic(sessionId, message);

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(Map.of(
                            "sessionId", sessionId,
                            "response: ", response));

        } catch (Exception e) {
            logger.error("채팅 처리 중 오류 발생: {}", e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "success", false,
                            "error", "CHAT_ERROR",
                            "message", "채팅 처리 중 오류가 발생했습니다: " + e.getMessage()));
        }
    }

    /**
     * 채팅 서비스 상태 확인
     */
    @GetMapping("/chat/status")
    public ResponseEntity<?> getChatStatus() {
        return ResponseEntity.ok(Map.of(
                "service", "MainService2 (Chat)",
                "status", "active",
                "endpoint", "/api/chat",
                "method", "POST",
                "parameters", Map.of(
                        "id", "세션 ID 또는 컨텍스트 ID",
                        "message", "사용자 메시지")));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleExceptions(Exception ex) {
        logger.error("컨트롤러 예외 처리: {}", ex.getMessage(), ex);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "success", false,
                        "error", "INTERNAL_ERROR",
                        "message", "서버 내부 오류가 발생했습니다: " + ex.getMessage()));
    }
}