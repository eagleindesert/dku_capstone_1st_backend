package com.apps.dku_capstone_1st.controller;

import java.util.Map;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.apps.dku_capstone_1st.model.User;
import com.apps.dku_capstone_1st.service.mainservice1.MainService1;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.AnalysisException;
import com.apps.dku_capstone_1st.service.chatsofuser.ChatsOfUserService;

/**
 * 파일 업로드 및 분석을 위한 REST API 컨트롤러
 * MongoDB 세션 기반 채팅 연동 포함
 */
@RestController
@RequestMapping("/api")
public class MainService1Controller {

    private static final Logger logger = LoggerFactory.getLogger(MainService1Controller.class);

    private final MainService1 mainService1;

    @Autowired
    private ChatsOfUserService chatsOfUserService;

    public MainService1Controller(MainService1 mainService1) {
        this.mainService1 = mainService1;
    }

    /**
     * 파일 업로드 정보 제공
     */
    @GetMapping("/upload")
    public ResponseEntity<?> getUploadInfo() {
        return ResponseEntity.ok(Map.of(
                "service", "MainService1 (File Analysis)",
                "message", "파일 업로드 및 분석 서비스입니다.",
                "endpoint", "/api/upload",
                "method", "POST",
                "contentType", "multipart/form-data",
                "parameter", "file",
                "integration", "분석 완료 후 자동으로 채팅 세션에 결과 저장됩니다."));
    }

    /**
     * 파일 업로드 및 분석 실행
     * 분석 완료 후 자동으로 채팅 세션에 결과 저장
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            logger.info("파일 업로드 및 분석 요청: {}", file.getOriginalFilename());

            // 현재 로그인된 사용자 정보 가져오기
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = "anonymous"; // 기본값

            if (authentication != null && authentication.isAuthenticated() &&
                    !"anonymousUser".equals(authentication.getPrincipal())) {
                User user = (User) authentication.getPrincipal();
                username = user.getUsername();
                logger.info("인증된 사용자의 파일 업로드: {}", username);
            } else {
                logger.warn("비인증 사용자의 파일 업로드");
            }

            // 파일 분석 실행 (내부적으로 채팅 세션에 결과 저장됨)
            Document report = mainService1.mainService1Logic(file);

            // 분석 완료 후 채팅 세션 ID 가져오기
            String sessionId = extractSessionIdFromReport(report);

            // ChatsOfUser에 사용자-세션 매핑 저장
            if (sessionId != null && !username.equals("anonymous")) {
                try {
                    chatsOfUserService.saveUserChatSession(username, sessionId, file.getOriginalFilename());
                    logger.info("사용자 채팅 세션 매핑 저장 완료: {} -> {}", username, sessionId);
                } catch (Exception e) {
                    logger.error("사용자 채팅 세션 매핑 저장 실패: {}", e.getMessage(), e);
                    // 매핑 저장 실패는 전체 프로세스를 중단시키지 않음
                }
            }

            // 핵심 정보만 포함한 간단한 응답
            return ResponseEntity.ok(report);

        } catch (AnalysisException e) {
            logger.error("파일 분석 오류: [{}] {}", e.getStepName(), e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getStepName(), e.getMessage()));

        } catch (Exception e) {
            logger.error("예상치 못한 오류: {}", e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("INTERNAL_ERROR", "서버 내부 오류가 발생했습니다"));
        }
    }

    /**
     * 분석 서비스 상태 확인
     */
    @GetMapping("/analysis/status")
    public ResponseEntity<?> getAnalysisStatus() {
        return ResponseEntity.ok(Map.of(
                "service", "MainService1 (File Analysis)",
                "status", "active",
                "workflow", Map.of(
                        "step1", "파일 업로드",
                        "step2", "해시 계산",
                        "step3", "VirusTotal 분석",
                        "step4", "LLM 분석",
                        "step5", "최종 보고서 생성",
                        "step6", "채팅 세션 자동 저장"),
                "integration", "MongoDB 기반 세션 채팅 연동"));
    }

    @ExceptionHandler(AnalysisException.class)
    public ResponseEntity<Object> handleAnalysisException(AnalysisException ex) {
        logger.error("분석 예외 처리: [{}] {}", ex.getStepName(), ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(createErrorResponse(ex.getStepName(), ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleGenericException(Exception ex) {
        logger.error("일반 예외 처리: {}", ex.getMessage(), ex);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorResponse("INTERNAL_ERROR", "서버 내부 오류가 발생했습니다"));
    }

    /**
     * 분석 보고서에서 세션 ID를 추출합니다.
     */
    private String extractSessionIdFromReport(Document report) {
        try {
            if (report != null && report.containsKey("sessionId")) {
                return report.getString("sessionId");
            }
            // 다른 필드명으로 저장된 경우 체크
            if (report != null && report.containsKey("session_id")) {
                return report.getString("session_id");
            }
            logger.warn("분석 보고서에서 세션 ID를 찾을 수 없습니다");
            return null;
        } catch (Exception e) {
            logger.error("세션 ID 추출 중 오류: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 오류 응답 객체를 생성합니다.
     */
    private Map<String, Object> createErrorResponse(String errorCode, String message) {
        return Map.of(
                "success", false,
                "errorCode", errorCode,
                "message", message,
                "timestamp", System.currentTimeMillis(),
                "chatIntegration", Map.of("enabled", false));
    }
}