package com.apps.dku_capstone_1st.service;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class VirusTotalService {

    private final OkHttpClient okHttpClient;
    
    @Value("${virustotal.api.key}")
    private String apiKey;

    public VirusTotalService(OkHttpClient okHttpClient) {
        this.okHttpClient = okHttpClient;
    }

    public String getFileReport(String fileId) throws IOException {
        Request request = new Request.Builder()
                .url("https://www.virustotal.com/api/v3/files/" + fileId)
                .get()
                .addHeader("accept", "application/json")
                .addHeader("x-apikey", apiKey)  // VirusTotal API는 API 키가 필요합니다
                .build();

        try (Response response = okHttpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }
            return response.body().string();
        }
    }
}