package com.apps.dku_capstone_1st.service.mock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoLLM.ReportFromVTToLLM;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * 디버깅/개발용 Mock LLM 서비스
 * 실제 LLM API 대신 미리 준비된 JSON 응답을 반환
 */
@Service
@ConditionalOnProperty(name = "debug.use-mock-llm", havingValue = "true")
public class MockLLMService {
    
    private static final Logger logger = LoggerFactory.getLogger(MockLLMService.class);
    
    @Value("${llm.mock.analysis-response-file:sample-llm-analysis-response.json}")
    private String analysisResponseFile;
    
    @Value("${llm.mock.chat-response-file:sample-llm-chat-response.json}")
    private String chatResponseFile;
    
    @Value("${llm.mock.response-delay:1000}")
    private long responseDelay;
    
    /**
     * 파일 분석용 Mock 응답 반환
     */
    public String getMockAnalysisResponse(String fileName, ReportFromVTToLLM reportFromVTToLLM) {
        logger.info("🔧 [DEBUG MODE] Mock LLM Analysis - fileName: {}", fileName);
        simulateApiDelay();
        return loadMockResponse(analysisResponseFile);
    }
    
    /**
     * 파일 없는 분석용 Mock 응답 반환  
     */
    public String getMockAnalysisResponse(ReportFromVTToLLM reportFromVTToLLM) {
        logger.info("🔧 [DEBUG MODE] Mock LLM Analysis - report: {}", 
                   reportFromVTToLLM != null ? "provided" : "null");
        simulateApiDelay();
        return loadMockResponse(analysisResponseFile);
    }
    
    /**
     * 채팅용 Mock 응답 반환
     */
    public String getMockChatResponse(String id, String message) {
        logger.info("🔧 [DEBUG MODE] Mock LLM Chat - id: {}, message: {}", id, message);
        simulateApiDelay();
        return loadMockResponse(chatResponseFile);
    }
    
    /**
     * Mock JSON 파일에서 응답 로드
     */
    private String loadMockResponse(String fileName) {
        try {
            ClassPathResource resource = new ClassPathResource("mock-data/" + fileName);
            byte[] bytes = Files.readAllBytes(Paths.get(resource.getURI()));
            String response = new String(bytes, StandardCharsets.UTF_8);
            logger.debug("Mock response loaded from {}: {}", fileName, response);
            return response;
        } catch (IOException e) {
            logger.error("Mock 데이터 로드 실패: {}", fileName, e);
            return getFallbackResponse();
        }
    }
    
    /**
     * API 지연 시뮬레이션
     */
    private void simulateApiDelay() {
        if (responseDelay > 0) {
            try {
                logger.debug("Simulating API delay: {}ms", responseDelay);
                Thread.sleep(responseDelay);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.warn("API 지연 시뮬레이션 중단됨");
            }
        }
    }
    
    /**
     * Mock 파일 로드 실패시 기본 응답
     */
    private String getFallbackResponse() {
        return """
                {
                    "analysis_result": "unknown",
                    "confidence_score": 0.5,
                    "message": "Mock 데이터 로드 실패 - 기본 응답",
                    "timestamp": "%s"
                }
                """.formatted(java.time.Instant.now().toString());
    }
}
