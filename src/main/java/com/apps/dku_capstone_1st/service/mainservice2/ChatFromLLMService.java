package com.apps.dku_capstone_1st.service.mainservice2;

import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.apps.dku_capstone_1st.repository.ReportFromVTToLLMRepo;

@Service
public class ChatFromLLMService {

    private RestTemplate restTemplate;
    private ReportFromVTToLLMRepo reportFromVTToLLMRepo;
    public ChatFromLLMService(RestTemplate restTemplate, ReportFromVTToLLMRepo reportFromVTToLLMRepo) {
        this.reportFromVTToLLMRepo = reportFromVTToLLMRepo;
        this.restTemplate = restTemplate;   
    }

    public String chatWithLLM(String id, String message){
        String url = "http://flask-app:5000/question"; // LLM 모델의 URL

        // 디버깅
        //System.out.println("id: " + id);
        //System.out.println("message: " + message);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("json_string", reportFromVTToLLMRepo.findById(id)); 
        body.add("question", message);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        // RestTemplate을 사용하여 POST 요청 전송
        // ML 모델의 응답 타입에 따라 String.class 부분을 변경해야 합니다.
        // 예를 들어, ML 모델이 JSON 형태의 보고서를 반환한다면 해당 클래스로 변경합니다.
        String LLMResponse = restTemplate.postForObject(url, requestEntity, String.class);

        return LLMResponse;
    }
}
