package com.apps.dku_capstone_1st.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/redis")
public class RedisSessionController {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * Redis 연결 상태 확인
     */
    @GetMapping("/health")
    public Map<String, Object> redisHealth() {
        Map<String, Object> result = new HashMap<>();
        try {
            // Redis ping 테스트
            String pong = redisTemplate.getConnectionFactory().getConnection().ping();
            result.put("status", "UP");
            result.put("ping", pong);
            result.put("message", "Redis 연결 성공");
        } catch (Exception e) {
            result.put("status", "DOWN");
            result.put("error", e.getMessage());
            result.put("message", "Redis 연결 실패");
        }
        return result;
    }

    /**
     * 현재 세션 정보 조회
     */
    @GetMapping("/session-info")
    public Map<String, Object> getSessionInfo(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        result.put("sessionId", session.getId());
        result.put("creationTime", session.getCreationTime());
        result.put("lastAccessedTime", session.getLastAccessedTime());
        result.put("maxInactiveInterval", session.getMaxInactiveInterval());
        result.put("isNew", session.isNew());
        
        // 세션 속성들
        Map<String, Object> attributes = new HashMap<>();
        session.getAttributeNames().asIterator().forEachRemaining(name -> 
            attributes.put(name, session.getAttribute(name))
        );
        result.put("attributes", attributes);
        
        return result;
    }

    /**
     * Redis에 저장된 세션 키 목록 조회
     */
    @GetMapping("/session-keys")
    public Map<String, Object> getSessionKeys() {
        Map<String, Object> result = new HashMap<>();
        try {
            // Spring Session Redis의 기본 키 패턴
            Set<String> sessionKeys = redisTemplate.keys("spring:session:sessions:*");
            Set<String> sessionExpireKeys = redisTemplate.keys("spring:session:sessions:expires:*");
            
            result.put("status", "success");
            result.put("sessionKeys", sessionKeys);
            result.put("sessionExpireKeys", sessionExpireKeys);
            result.put("totalSessions", sessionKeys.size());
        } catch (Exception e) {
            result.put("status", "error");
            result.put("error", e.getMessage());
        }
        return result;
    }

    /**
     * 테스트용 세션 데이터 설정
     */
    @GetMapping("/test-session")
    public Map<String, Object> testSession(HttpSession session) {
        session.setAttribute("testData", "Redis Session Test - " + System.currentTimeMillis());
        session.setAttribute("userInfo", "TestUser");
        
        Map<String, Object> result = new HashMap<>();
        result.put("message", "테스트 데이터가 세션에 저장되었습니다.");
        result.put("sessionId", session.getId());
        result.put("testData", session.getAttribute("testData"));
        result.put("userInfo", session.getAttribute("userInfo"));
        
        return result;
    }
}