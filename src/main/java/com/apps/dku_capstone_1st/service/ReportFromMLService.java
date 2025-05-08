package com.apps.dku_capstone_1st.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service

public class ReportFromMLService {
    @Value("${file.upload-dir}")
    private String uploadDir;

    public String getReportFromML(String fileName) {
        // ML 모델을 사용하여 파일 ID에 대한 보고서를 생성하는 로직을 구현합니다.
        // 이 예제에서는 단순히 파일 ID를 반환합니다.
        // 실제로는 ML 모델을 호출하고 결과를 처리해야 합니다.
        
        return "Report for file ID: " + fileName;
    }
}
