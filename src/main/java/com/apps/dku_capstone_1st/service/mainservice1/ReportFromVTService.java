package com.apps.dku_capstone_1st.service.mainservice1;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import org.springframework.data.mongodb.core.MongoTemplate;
import java.io.IOException;

//파일 리포트를 요청하고 받는 서비스
@Service
public class ReportFromVTService {

    private OkHttpClient okHttpClient;

    public ReportFromVTService(OkHttpClient okHttpClient, MongoTemplate mongoTemplate) {
        this.okHttpClient = okHttpClient;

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
            return responseBody;
        }
    }
}