package com.apps.dku_capstone_1st.service.mainservice2;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import com.apps.dku_capstone_1st.repository.ReportFromVTToLLMRepo;
import com.apps.dku_capstone_1st.service.mainservice1.ReportFromLLMService;
import com.fasterxml.jackson.databind.ObjectMapper;  // 추가 임포트

@Service
public class ChatFromLLMService {
    private static final Logger logger = LoggerFactory.getLogger(ReportFromLLMService.class);

    private RestTemplate restTemplate;
    private ReportFromVTToLLMRepo reportFromVTToLLMRepo;

    // ObjectMapper를 DI로 주입 (Spring의 기본 Bean 사용)
    private final ObjectMapper objectMapper;

    // 생성자에서 주입
    public ChatFromLLMService(RestTemplate restTemplate, ReportFromVTToLLMRepo reportFromVTToLLMRepo, ObjectMapper objectMapper) {
        this.reportFromVTToLLMRepo = reportFromVTToLLMRepo;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;  // DI 주입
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

    public String chatWithLLM(String id, String message) {
        String url = "http://flask-app:5000/question"; // LLM 모델의 URL
        String userLevel = getCurrentUserLevel();

        // 디버깅
        // System.out.println("id: " + id);
        // System.out.println("message: " + message);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        // Optional 처리: 데이터가 존재하면 추가, 없으면 예외 또는 기본값 처리
        var reportOpt = reportFromVTToLLMRepo.findById(id);
        if (reportOpt.isPresent()) {
            try {
                String jsonString = objectMapper.writeValueAsString(reportOpt.get());  // 객체를 JSON 문자열로 변환
                body.add("json_string", jsonString);  // JSON 문자열 추가
                logger.debug("Report found for id {}: {}", id, jsonString);  // JSON 로깅
            } catch (Exception e) {
                logger.error("JSON 변환 오류 for id {}: {}", id, e.getMessage());
                throw new RuntimeException("JSON 변환 실패: " + id);
            }
        } else {
            logger.warn("Report not found for id: {}", id);
            throw new RuntimeException("Report not found for id: " + id);
        }

        body.add("question", message);
        body.add("user_level", userLevel);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        // RestTemplate을 사용하여 POST 요청 전송
        // ML 모델의 응답 타입에 따라 String.class 부분을 변경해야 합니다.
        // 예를 들어, ML 모델이 JSON 형태의 보고서를 반환한다면 해당 클래스로 변경합니다.
        String LLMResponse = restTemplate.postForObject(url, requestEntity, String.class);

        return LLMResponse;
    }
}
