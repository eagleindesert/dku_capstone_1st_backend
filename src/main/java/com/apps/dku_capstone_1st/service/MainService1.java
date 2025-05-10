package com.apps.dku_capstone_1st.service;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.fasterxml.jackson.databind.ObjectMapper; // Add this import
import com.fasterxml.jackson.core.JsonProcessingException; // Add this import for exception handling

import com.apps.dku_capstone_1st.model.ReportFromML;
import com.apps.dku_capstone_1st.model.reportfromVT.ReportFromVT;
import com.apps.dku_capstone_1st.repository.ReportFromMLRepo;
import com.apps.dku_capstone_1st.repository.ReportFromVTRepo;

// 이 서비스는 MainService1의 비즈니스 로직을 처리함
// 파일 업로드, 분석 요청, 결과 저장, 결과 리턴 등의 일련의 과정을 처리하는 서비스
@Service
public class MainService1 {
    @Value("${file.upload-dir}")
    private String uploadDir;

    private FileUploadService fileUploadService;
    private ReportFromVTService virusTotalService;
    private ReportSearchFromVTRepoService reportFromVTService;
    private FileHashService fileHashService;
    private ReportSaveService reportSaveService;
    private ReportFromMLService reportFromMLService;
    private ObjectMapper objectMapper;
    private ReportFromMLRepo reportFromMLRepo;
    private ReportFromVTRepo reportFromVTRepo;

    public MainService1(FileUploadService fileUploadService, ReportFromVTService virusTotalService,
            ReportSearchFromVTRepoService reportFromVTService, FileHashService fileHashService,
            ReportSaveService reportSaveService, ReportFromMLService reportFromMLService,
            ObjectMapper objectMapper, ReportFromMLRepo reportFromMLRepo,
            ReportFromVTRepo reportFromVTRepo) {
        this.fileUploadService = fileUploadService;
        this.virusTotalService = virusTotalService;
        this.reportFromVTService = reportFromVTService;
        this.fileHashService = fileHashService;
        this.reportSaveService = reportSaveService;
        this.reportFromMLService = reportFromMLService;
        this.objectMapper = objectMapper;
        this.reportFromMLRepo = reportFromMLRepo;
        this.reportFromVTRepo = reportFromVTRepo;
    }

    // FinalReport를 리턴하는 메인 로직
    public String mainServiceLogic1(MultipartFile file) throws NoSuchAlgorithmException, IOException {
        String responseFromML = null;

        // 파일 업로드 후 디렉토리에 저장, 파일 이름 리턴
        Map<String, String> response = fileUploadService.storeFile(file);

        // FileHashService를 사용하여 파일 해시값 계산, SHA-256 해시값 리턴
        String fileHash = fileHashService.calculateSHA256Hash(response.get("fileName"));

        // VirusTotalService를 사용하여 파일 해시값을 VirusTotal에 전송하고 보고서 받음
        String responseFromVT = virusTotalService.getFileReport(fileHash);
        // String vtResponse = null; // 임시로 null로 설정

        // ReportSaveService를 사용하여 보고서를 MongoDB에 저장, 보고서의 ObjectId 리턴
        String reportIdFromVT = reportSaveService.saveFileReport(responseFromVT, "vtapireports");

        // apk 파일인지 체크 후, apk 파일이면 머신러닝 모델에 전송하고 보고서 받음
        if (response.get("isApk") == "true") {
            responseFromML = reportFromMLService.getReportFromML(response.get("fileName"));
        }

        // ReportSaveService를 사용하여 머신러닝 모델에서 받은 보고서를 MongoDB에 저장
        String reportIdFromML = reportSaveService.saveFileReport(responseFromML, "reportfromML");

        // MongoDB에 저장된 보고서를 ReportFromVTRepo를 사용하여 조회, 최종 보고서 리턴
        ReportFromVT reportFromVT = reportFromVTRepo.findById(reportIdFromVT).orElse(null);

        // MongoDB에 저장된 보고서를 ReportFromMLRepo를 사용하여 조회, 최종 보고서 리턴
        ReportFromML reportFromML = reportFromMLRepo.findById(reportIdFromML).orElse(null);

        String finalReport = "{" + "\"reportFromVT\":" + objectMapper.writeValueAsString(reportFromVT) + "," +
                "\"reportFromML\":" + objectMapper.writeValueAsString(reportFromML) + "}";

        // 최종 보고서를 사용자에게 리턴 (프로토타입 로직)
        return finalReport;
    }
}
