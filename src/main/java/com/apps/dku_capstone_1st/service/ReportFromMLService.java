package com.apps.dku_capstone_1st.service;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service

public class ReportFromMLService {
    @Value("${file.upload-dir}")
    private String uploadDir;

    // ML 모델을 사용하여 파일 ID에 대한 보고서를 리턴하는 로직을 구현해야 함.
    public String getReportFromML(String fileName) {
        
        
        String url = "http://localhost:5000/upload"; // 머신러닝 모델의 URL
        Path filePath = Paths.get(uploadDir, fileName); // 파일 경로
        
        return null;
    }
}
