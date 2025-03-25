package com.apps.dku_capstone_1st.service;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;
import org.bson.Document;

import java.io.IOException;

@Service
public class VirusTotalService {

    private OkHttpClient okHttpClient;
    private MongoTemplate mongoTemplate;

    public VirusTotalService(OkHttpClient okHttpClient, MongoTemplate mongoTemplate) {
        this.okHttpClient = okHttpClient;
        this.mongoTemplate = mongoTemplate;
    }

    @Value("${virustotal.api.key}")
    private String apiKey;

    public String getFileReport(String fileId) throws IOException {
        Request request = new Request.Builder()
                .url("https://www.virustotal.com/api/v3/files/" + fileId)
                .get()
                .addHeader("accept", "application/json")
                .addHeader("x-apikey", apiKey) // VirusTotal API는 API 키가 필요합니다
                .build();

        try (Response response = okHttpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }
            String responseBody = response.body().string();
            saveFileReport(responseBody);
            return responseBody;
        }
    }

    public void saveFileReport(String jsonString) {
          // String을 MongoDB Document로 변환
          Document document = Document.parse(jsonString);
          // 컬렉션에 저장
          mongoTemplate.save(document, "VTApiReports"); //대소문자 구별
    }
}