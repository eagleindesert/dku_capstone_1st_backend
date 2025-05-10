package com.apps.dku_capstone_1st.service;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.apps.dku_capstone_1st.model.reportfromVT.ReportFromVT;

// 이 서비스는 MainService1의 비즈니스 로직을 처리함
// 파일 업로드, 분석 요청, 결과 저장, 결과 리턴 등의 일련의 과정을 처리하는 서비스
@Service
public class MainService1 {
    @Value("${file.upload-dir}")
    private String uploadDir;

    private FileUploadService fileUploadService;
    private VirusTotalService virusTotalService;
    private ReportFromVTService finalReportService;
    private FileHashService fileHashService;
    private ReportSaveService reportSaveService;
    private ReportFromMLService reportFromMLService;

    public MainService1(FileUploadService fileUploadService, VirusTotalService virusTotalService,
            ReportFromVTService finalReportService, FileHashService fileHashService,
            ReportSaveService reportSaveService, ReportFromMLService reportFromMLService) {
        this.fileUploadService = fileUploadService;
        this.virusTotalService = virusTotalService;
        this.finalReportService = finalReportService;
        this.fileHashService = fileHashService;
        this.reportSaveService = reportSaveService;
        this.reportFromMLService = reportFromMLService;
    }

    // finalReport를 리턴하는 메인 로직
    public ReportFromVT mainServiceLogic1(MultipartFile file) throws NoSuchAlgorithmException, IOException {
        // 1. 파일 업로드 후 디렉토리에 저장, 파일 이름 리턴
        Map<String, String> response = fileUploadService.storeFile(file);

        /*
         * // 1-1. apk 파일인지 체크 후, apk 파일이면 머신러닝 모델에 전달하는 로직
         * if (response.get("isApk") == "true") {
         * String reportFromML = mainServiceLogic2(response.get("fileName"));
         * }
         */

        // 2. FileHashService를 사용하여 파일 해시값 계산, SHA-256 해시값 리턴
        String fileHash = fileHashService.calculateSHA256Hash(response.get("fileName"));

        // 3. VirusTotalService를 사용하여 파일 해시값을 VirusTotal에 전송하고 보고서 받음
        String vtResponse = virusTotalService.getFileReport(fileHash);
        // String vtResponse = null; // 임시로 null로 설정

        // 4. ReportSaveService를 사용하여 보고서를 MongoDB에 저장, 보고서의 ObjectId 리턴
        String reportId = reportSaveService.saveFileReportFromVT(vtResponse, "vtapireports");

        // 5. MongoDB에 저장된 보고서를 FinalReportService를 사용하여 조회, 최종 보고서 리턴
        ReportFromVT finalReport = finalReportService.findDocumentById(reportId);

        // 6. 보고서를 사용자에게 리턴 (프로토타입 로직)
        return finalReport;
    }

    // 파일을 머신러닝모델에 전달하여 그에 대한 정보를 반환받는 로직
    public String mainServiceLogic2(String fileName) throws NoSuchAlgorithmException, IOException {
        String report = reportFromMLService.getReportFromML(fileName);
        return report;
    }
}
