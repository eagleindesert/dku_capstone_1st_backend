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
 */
@RestController
public class MainService1Controller {

    private static final Logger logger = LoggerFactory.getLogger(MainService1Controller.class);
    
    private final MainService1 mainService1;

    public MainService1Controller(MainService1 mainService1) {
        this.mainService1 = mainService1;
    }

    @GetMapping("/upload")
    public ResponseEntity<?> getUploadInfo() {
        return ResponseEntity.ok(Map.of(
            "message", "파일 업로드 엔드포인트입니다.",
            "method", "POST",
            "endpoint", "/upload",
            "contentType", "multipart/form-data",
            "parameter", "file"
        ));
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            Document report = mainService1.mainService1Logic(file);
            return ResponseEntity.ok(report);
        } catch (AnalysisException e) {
            logger.error("파일 분석 오류: {}", e.getMessage());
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
    private Object createErrorResponse(String errorCode, String message) {
        return new ErrorResponse(errorCode, message, System.currentTimeMillis());
    }
    
    /**
     * 오류 응답을 위한 내부 클래스
     */
    public static class ErrorResponse {
        private final String errorCode;
        private final String message;
        private final long timestamp;
        
        public ErrorResponse(String errorCode, String message, long timestamp) {
            this.errorCode = errorCode;
            this.message = message;
            this.timestamp = timestamp;
        }        public String getErrorCode() { return errorCode; }
        public String getMessage() { return message; }
        public long getTimestamp() { return timestamp; }
    }
}