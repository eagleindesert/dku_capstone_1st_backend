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
import com.apps.dku_capstone_1st.service.mainservice2.MainService2;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.AnalysisException;

/**
 * 파일 분석과 채팅 기능을 통합한 컨트롤러
 * MainService1(파일 분석)과 MainService2(채팅) 간의 연동을 관리합니다.
 */
@RestController
@RequestMapping("/integrated")
public class IntegratedAnalysisController {
    
    private static final Logger logger = LoggerFactory.getLogger(IntegratedAnalysisController.class);
    
    private final MainService1 mainService1;
    private final MainService2 mainService2;
    
    public IntegratedAnalysisController(MainService1 mainService1, MainService2 mainService2) {
        this.mainService1 = mainService1;
        this.mainService2 = mainService2;
    }
    
    /**
     * 파일을 업로드하고 분석한 후, 결과를 채팅로그에 자동으로 저장합니다.
     * 분석 완료 후 채팅 세션 ID를 반환하여 후속 질문을 할 수 있게 합니다.
     * 
     * @param file 분석할 파일
     * @return 분석 결과와 채팅 세션 정보
     */
    @PostMapping("/analyze-with-chat")
    public ResponseEntity<?> analyzeFileWithChatIntegration(
            @RequestParam("file") MultipartFile file) {
        
        try {
            logger.info("통합 파일 분석 요청: {}", file.getOriginalFilename());
            
            // 1. 파일 분석 실행 (내부적으로 채팅로그에 결과 저장됨)
            Document analysisResult = mainService1.mainService1Logic(file);
            
            // 2. 성공 응답에 분석 결과와 채팅 준비 정보 포함
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "파일 분석이 완료되었습니다. 분석 결과가 채팅에 저장되어 질문을 시작할 수 있습니다.",
                "fileName", file.getOriginalFilename(),
                "analysisComplete", true,
                "chatEnabled", true,
                "nextSteps", "이제 /integrated/chat 엔드포인트를 통해 분석 결과에 대해 질문할 수 있습니다."
            ));
            
        } catch (AnalysisException e) {
            logger.error("파일 분석 실패: {}", e.getMessage());
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                    "success", false,
                    "error", e.getStepName(),
                    "message", e.getMessage(),
                    "chatEnabled", false
                ));
        } catch (Exception e) {
            logger.error("통합 분석 처리 중 예상치 못한 오류: {}", e.getMessage(), e);
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                    "success", false,
                    "error", "INTERNAL_ERROR",
                    "message", "서버 내부 오류가 발생했습니다.",
                    "chatEnabled", false
                ));
        }
    }
    
    /**
     * 분석된 결과에 대해 질문하고 답변을 받습니다.
     * 기존 MainService2의 채팅 기능을 활용합니다.
     * 
     * @param reportId 분석 보고서 ID (옵션)
     * @param message 사용자 질문
     * @return LLM의 답변
     */
    @PostMapping("/chat")
    public ResponseEntity<?> chatAboutAnalysis(
            @RequestParam(value = "reportId", required = false) String reportId,
            @RequestParam("message") String message) {
        
        try {
            logger.info("분석 결과 질문 요청: {}", message);
            
            // MainService2의 채팅 로직 활용
            // reportId가 없으면 기본값 사용 (최근 분석 결과 참조)
            String effectiveReportId = reportId != null ? reportId : "latest";
            
            String response = mainService2.mainService2Logic(effectiveReportId, message);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", response,
                "reportId", effectiveReportId
            ));
            
        } catch (Exception e) {
            logger.error("채팅 처리 중 오류 발생: {}", e.getMessage(), e);
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                    "success", false,
                    "error", "CHAT_ERROR",
                    "message", "채팅 처리 중 오류가 발생했습니다: " + e.getMessage()
                ));
        }
    }
    
    /**
     * 서비스 상태 확인
     */
    @GetMapping("/status")
    public ResponseEntity<?> getServiceStatus() {
        return ResponseEntity.ok(Map.of(
            "service", "IntegratedAnalysisController",
            "status", "active",
            "endpoints", Map.of(
                "analyze", "/integrated/analyze-with-chat (POST)",
                "chat", "/integrated/chat (POST)",
                "status", "/integrated/status (GET)"
            ),
            "description", "파일 분석과 채팅 기능이 통합된 서비스입니다."
        ));
    }
    
    @ExceptionHandler(AnalysisException.class)
    public ResponseEntity<Object> handleAnalysisException(AnalysisException ex) {
        logger.error("분석 예외 처리: [{}] {}", ex.getStepName(), ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                    "success", false,
                    "error", ex.getStepName(),
                    "message", ex.getMessage()
                ));
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleGenericException(Exception ex) {
        logger.error("일반 예외 처리: {}", ex.getMessage(), ex);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                    "success", false,
                    "error", "INTERNAL_ERROR",
                    "message", "서버 내부 오류가 발생했습니다"
                ));
    }
}
