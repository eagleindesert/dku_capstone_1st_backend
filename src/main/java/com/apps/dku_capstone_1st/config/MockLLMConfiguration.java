package com.apps.dku_capstone_1st.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import com.apps.dku_capstone_1st.service.mainservice1.ReportFromLLMService;
import com.apps.dku_capstone_1st.service.mainservice2.ChatFromLLMService;
import com.apps.dku_capstone_1st.service.mock.MockLLMService;
import com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoLLM.ReportFromVTToLLM;

/**
 * 디버깅/개발 환경에서 Mock LLM 서비스를 사용하도록 하는 구성
 * 
 * 사용법:
 * 1. application-development.properties에서 debug.use-mock-llm=true 설정
 * 2. spring.profiles.active=development 설정
 * 3. 애플리케이션 실행시 Mock 데이터 사용됨
 */
@Configuration
public class MockLLMConfiguration {

    /**
     * 개발 프로파일에서 ReportFromLLMService를 Mock으로 래핑
     */
    @Bean
    @Primary
    @Profile("development") 
    @ConditionalOnProperty(name = "debug.use-mock-llm", havingValue = "true")
    public ReportFromLLMServiceWrapper mockReportFromLLMService(
            ReportFromLLMService originalService, 
            MockLLMService mockService) {
        return new ReportFromLLMServiceWrapper(originalService, mockService);
    }

    /**
     * 개발 프로파일에서 ChatFromLLMService를 Mock으로 래핑  
     */
    @Bean
    @Primary
    @Profile("development")
    @ConditionalOnProperty(name = "debug.use-mock-llm", havingValue = "true") 
    public ChatFromLLMServiceWrapper mockChatFromLLMService(
            ChatFromLLMService originalService, 
            MockLLMService mockService) {
        return new ChatFromLLMServiceWrapper(originalService, mockService);
    }
    
    /**
     * ReportFromLLMService Wrapper - 기존 인터페이스 유지하며 Mock 적용
     */
    public static class ReportFromLLMServiceWrapper extends ReportFromLLMService {
        private final ReportFromLLMService originalService;
        private final MockLLMService mockService;
        
        public ReportFromLLMServiceWrapper(ReportFromLLMService originalService, MockLLMService mockService) {
            super(null, null); // RestTemplate은 Mock에서 사용하지 않음
            this.originalService = originalService;
            this.mockService = mockService;
        }
        
        @Override
        public String getReportFromLLM(String fileName, ReportFromVTToLLM reportFromVTToLLM) {
            return mockService.getMockAnalysisResponse(fileName, reportFromVTToLLM);
        }
        
        @Override
        public String getReportFromLLM(ReportFromVTToLLM reportFromVTToLLM) {
            return mockService.getMockAnalysisResponse(reportFromVTToLLM);
        }
    }
    
    /**
     * ChatFromLLMService Wrapper - 기존 인터페이스 유지하며 Mock 적용
     */  
    public static class ChatFromLLMServiceWrapper extends ChatFromLLMService {
        private final ChatFromLLMService originalService;
        private final MockLLMService mockService;
        
        public ChatFromLLMServiceWrapper(ChatFromLLMService originalService, MockLLMService mockService) {
            super(null, null, null); // RestTemplate과 Repository는 Mock에서 사용하지 않음  
            this.originalService = originalService;
            this.mockService = mockService;
        }
        
        @Override
        public String chatWithLLM(String id, String message) {
            return mockService.getMockChatResponse(id, message);
        }
    }
}
