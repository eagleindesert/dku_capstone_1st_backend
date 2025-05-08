package com.apps.dku_capstone_1st.service;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders; 
import org.springframework.http.MediaType; 

@Service
public class ReportFromMLService {
    @Value("${file.upload-dir}")
    private String uploadDir;

    private RestTemplate restTemplate;

    public ReportFromMLService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // ML 모델을 사용하여 파일 ID에 대한 보고서를 리턴하는 로직을 구현해야 함.
    public String getReportFromML(String fileName) {
        String url = "http://localhost:5000/upload"; // 머신러닝 모델의 URL
        Path filePath = Paths.get(uploadDir, fileName); // 파일 경로

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new FileSystemResource(filePath)); // "file"은 서버에서 파일을 받는 파라미터 이름이어야 합니다.

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        // RestTemplate을 사용하여 POST 요청 전송
        // ML 모델의 응답 타입에 따라 String.class 부분을 변경해야 합니다.
        // 예를 들어, ML 모델이 JSON 형태의 보고서를 반환한다면 해당 클래스로 변경합니다.
        String mlResponse = restTemplate.postForObject(url, requestEntity, String.class);

        // mlResponse를 OriginReportFromVT 객체로 변환하는 로직이 필요합니다.
        // 이 부분은 ML 모델의 실제 응답 형식에 따라 구현해야 합니다.
        // 예시: ObjectMapper를 사용하여 JSON 문자열을 객체로 변환
        // ObjectMapper objectMapper = new ObjectMapper();
        // OriginReportFromVT reportFromML = objectMapper.readValue(mlResponse,
        // OriginReportFromVT.class);
        // return reportFromML;

        return mlResponse;
    }
}
