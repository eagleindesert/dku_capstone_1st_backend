package com.apps.dku_capstone_1st.controller;

import java.util.Map;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.apps.dku_capstone_1st.service.mainservice1.MainService1;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.AnalysisException;

/**
 * 파일 업로드 및 분석을 위한 REST API 컨트롤러
 * MongoDB 세션 기반 채팅 연동 포함
 */
@RestController
@RequestMapping("/api")
public class MainService1Controller {

    private static final Logger logger = LoggerFactory.getLogger(MainService1Controller.class);
    
    private final MainService1 mainService1;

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
            "integration", "분석 완료 후 자동으로 채팅 세션에 결과 저장됩니다."
        ));
    }

    /**
     * 파일 업로드 및 분석 실행
     * 분석 완료 후 자동으로 채팅 세션에 결과 저장
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            logger.info("파일 업로드 및 분석 요청: {}", file.getOriginalFilename());
            
            // 파일 분석 실행 (내부적으로 채팅 세션에 결과 저장됨)
            Document report = mainService1.mainService1Logic(file);
            
            // 성공 응답 (채팅 연동 정보 포함)
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "파일 분석이 완료되었습니다.",
                "fileName", file.getOriginalFilename(),
                "analysisResult", report,
                "chatIntegration", Map.of(
                    "enabled", true,
                    "message", "분석 결과가 채팅 세션에 자동 저장되었습니다.",
                    "chatEndpoint", "/api/chat",
                    "usage", "이제 채팅을 통해 분석 결과에 대해 질문할 수 있습니다."
                )
            ));
            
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
                "step6", "채팅 세션 자동 저장"
            ),
            "integration", "MongoDB 기반 세션 채팅 연동"
        ));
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
     * 오류 응답 객체를 생성합니다.
     */
    private Map<String, Object> createErrorResponse(String errorCode, String message) {
        return Map.of(
            "success", false,
            "errorCode", errorCode,
            "message", message,
            "timestamp", System.currentTimeMillis(),
            "chatIntegration", Map.of("enabled", false)
        );
    }
}