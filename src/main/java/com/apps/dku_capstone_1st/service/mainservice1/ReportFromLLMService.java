package com.apps.dku_capstone_1st.service.mainservice1;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.apps.dku_capstone_1st.model.User;
import com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoLLM.ReportFromVTToLLM;
import com.apps.dku_capstone_1st.service.mock.MockLLMService;
import com.fasterxml.jackson.databind.ObjectMapper; // 추가 임포트

/**
 * 수정된 ReportFromLLMService - Mock 기능 추가
 * 
 * 기존 코드 수정 최소화:
 * 1. @Value와 @Autowired 추가 (3줄)
 * 2. 각 메서드 시작 부분에 조건문 추가 (3줄씩)
 */
@Service
public class ReportFromLLMService {
    private static final Logger logger = LoggerFactory.getLogger(ReportFromLLMService.class);

    @Value("${file.upload-dir}")
    private String uploadDir;

    // 🔧 추가: Mock 사용 여부 설정
    @Value("${debug.use-mock-llm:false}")
    private boolean useMockLLM;

    // 🔧 추가: Mock 서비스 주입 (개발 프로파일에서만 활성화)
    @Autowired(required = false)
    private MockLLMService mockLLMService;

    private RestTemplate restTemplate;

    // ObjectMapper를 DI로 주입
    private final ObjectMapper objectMapper;

    // 생성자에서 ObjectMapper 주입
    public ReportFromLLMService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * 현재 로그인한 사용자의 level을 가져오는 헬퍼 메서드
     * Redis 세션에서 최신 정보를 조회 (AuthRestController의 setLevel에서 Redis 동기화됨)
     */
    private String getCurrentUserLevel() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof User) {
                User sessionUser = (User) authentication.getPrincipal();

                logger.info("✅ Redis 세션에서 사용자 level 조회 성공 - username: {}, level: {}",
                        sessionUser.getUsername(), sessionUser.getLevel());
                return sessionUser.getLevel();
            }
            logger.warn("⚠️ 인증된 사용자를 찾을 수 없음, 기본값 'novice' 반환");
            return "novice"; // 기본값
        } catch (Exception e) {
            logger.error("❌ 사용자 level 조회 중 오류 발생", e);
            return "novice"; // 기본값
        }
    }

    // APK 일 경우
    public String getReportFromLLM(String fileName, ReportFromVTToLLM reportFromVTToLLM) {
        logger.info("🔍 getReportFromLLM 호출 - useMockLLM: {}, mockLLMService: {}", useMockLLM,
                mockLLMService != null ? "available" : "null");

        // 🔧 추가: Mock 사용 조건 확인
        if (useMockLLM && mockLLMService != null) {
            logger.info("🎭 Mock LLM 서비스 사용 - fileName: {}", fileName);
            return mockLLMService.getMockAnalysisResponse(fileName, reportFromVTToLLM);
        }

        logger.info("🌐 실제 LLM API 호출 - URL: http://flask-app:5000/analyze");
        // 🔄 기존 코드 그대로 유지
        String url = "http://flask-app:5000/analyze"; // 머신러닝 모델의 URL
        Path filePath = Paths.get(uploadDir, fileName); // 파일 경로

        // 현재 사용자의 level 가져오기
        String userLevel = getCurrentUserLevel();
        logger.info("👤 현재 사용자 level: {}", userLevel);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new FileSystemResource(filePath)); // "file"은 서버에서 파일을 받는 파라미터 이름이어야 합니다.
        try {
            String jsonString = objectMapper.writeValueAsString(reportFromVTToLLM); // 객체를 JSON 문자열로 변환
            body.add("json_string", jsonString); // JSON 문자열 추가
        } catch (Exception e) {
            logger.error("JSON 변환 오류: {}", e.getMessage());
            throw new RuntimeException("JSON 변환 실패");
        }
        body.add("user_level", userLevel); // 사용자 level 추가

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        // RestTemplate을 사용하여 POST 요청 전송
        // ML 모델의 응답 타입에 따라 String.class 부분을 변경해야 합니다.
        // 예를 들어, ML 모델이 JSON 형태의 보고서를 반환한다면 해당 클래스로 변경합니다.
        String LLMResponse = restTemplate.postForObject(url, requestEntity, String.class);

        return LLMResponse;
    }

    // 일반적인 모든 경우 (APK 제외)
    public String getReportFromLLM(ReportFromVTToLLM reportFromVTToLLM) {
        logger.info("🔍 getReportFromLLM(오버로드) 호출 - useMockLLM: {}, mockLLMService: {}", useMockLLM,
                mockLLMService != null ? "available" : "null");

        // 🔧 추가: Mock 사용 조건 확인
        if (useMockLLM && mockLLMService != null) {
            logger.info("🎭 Mock LLM 서비스 사용 (오버로드 메서드)");
            return mockLLMService.getMockAnalysisResponse(reportFromVTToLLM);
        }

        logger.info("🌐 실제 LLM API 호출 (오버로드) - URL: http://flask-app:5000/analyze");
        // 🔄 기존 코드 그대로 유지
        String url = "http://flask-app:5000/analyze"; // 머신러닝 모델의 URL

        // 현재 사용자의 level 가져오기
        String userLevel = getCurrentUserLevel();
        logger.info("👤 현재 사용자 level: {}", userLevel);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        try {
            String jsonString = objectMapper.writeValueAsString(reportFromVTToLLM); // 객체를 JSON 문자열로 변환
            body.add("json_string", jsonString); // JSON 문자열 추가
        } catch (Exception e) {
            logger.error("JSON 변환 오류: {}", e.getMessage());
            throw new RuntimeException("JSON 변환 실패");
        }
        body.add("user_level", userLevel); // 사용자 level 추가

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        // RestTemplate을 사용하여 POST 요청 전송
        // ML 모델의 응답 타입에 따라 String.class 부분을 변경해야 합니다.
        // 예를 들어, ML 모델이 JSON 형태의 보고서를 반환한다면 해당 클래스로 변경합니다.
        String LLMResponse = restTemplate.postForObject(url, requestEntity, String.class);

        return LLMResponse;
    }
}
