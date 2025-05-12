package com.apps.dku_capstone_1st.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.apps.dku_capstone_1st.model.ReportFromML;
import com.apps.dku_capstone_1st.model.reportfromVTtoFE.ReportFromVTToFE;
import com.apps.dku_capstone_1st.model.reportfromVTtoLLM.ReportFromVTToLLM;
import com.apps.dku_capstone_1st.repository.ReportFromMLRepo;
import com.apps.dku_capstone_1st.repository.ReportFromVTToFERepo;
import com.apps.dku_capstone_1st.repository.ReportFromVTToLLMRepo;

// 이 서비스는 MainService1의 비즈니스 로직을 처리함
// 파일 업로드, 분석 요청, 결과 저장, 결과 리턴 등의 일련의 과정을 처리하는 서비스
@Service
public class MainService1 {
    @Value("${file.upload-dir}")
    private String uploadDir;

    private FileUploadService fileUploadService;
    private ReportFromVTService virusTotalService;
    private FileHashService fileHashService;
    private ReportSaveService reportSaveService;
    private ReportFromMLService reportFromMLService;
    private ReportFromMLRepo reportFromMLRepo;
    private ReportFromVTToFERepo reportFromVTToFERepo;
    private ReportFromVTToLLMRepo reportFromVTToLLMRepo;
    private ReportMergeService reportMergeService;

    public MainService1(FileUploadService fileUploadService, ReportFromVTService virusTotalService,
            FileHashService fileHashService, ReportSaveService reportSaveService,
            ReportFromMLService reportFromMLService, ReportFromMLRepo reportFromMLRepo,
            ReportFromVTToFERepo reportFromVTRepo, ReportMergeService reportMergeService,
            ReportFromVTToLLMRepo reportFromVTToLLMRepo) {
        this.fileUploadService = fileUploadService;
        this.virusTotalService = virusTotalService;
        this.fileHashService = fileHashService;
        this.reportSaveService = reportSaveService;
        this.reportFromMLService = reportFromMLService;
        this.reportFromMLRepo = reportFromMLRepo;
        this.reportFromVTToFERepo = reportFromVTRepo;
        this.reportMergeService = reportMergeService;
        this.reportFromVTToLLMRepo = reportFromVTToLLMRepo;
    }

    // FinalReport를 리턴하는 메인 로직
    public String mainServiceLogic1(MultipartFile file) throws Exception {

        // 파일 업로드 후 디렉토리에 저장, 파일 이름 리턴
        Map<String, String> response = fileUploadService.storeFile(file);

        // FileHashService를 사용하여 파일 해시값 계산, SHA-256 해시값 리턴
        String fileHash = fileHashService.calculateSHA256Hash(response.get("fileName"));

        // VirusTotalService를 사용하여 파일 해시값을 VirusTotal에 전송하고 보고서 받음
        String responseFromVT = virusTotalService.getFileReport(fileHash);

        // ReportSaveService를 사용하여 보고서를 MongoDB에 저장, 보고서의 ObjectId 리턴
        String reportIdFromVT = reportSaveService.saveFileReport(responseFromVT, "vtapireports");

        // MongoDB에 저장된 보고서를 ReportFromVTRepo를 사용하여 조회, 보고서 리턴
        ReportFromVTToFE reportFromVT = reportFromVTToFERepo.findById(reportIdFromVT).orElse(null);

        // 파일이 apk 파일이면 발생되는 추가 로직 
        ReportFromML reportFromML = null;
        if (response.get("isApk") == "true") {

            // apk 파일인지 체크 후, apk 파일이면 머신러닝 모델에 전송하고 보고서 받음
            String responseFromML = reportFromMLService.getReportFromML(response.get("fileName"));

            // ReportSaveService를 사용하여 머신러닝 모델에서 받은 보고서를 MongoDB에 저장, 보고서의 ObjectId 리턴
            String reportIdFromML = reportSaveService.saveFileReport(responseFromML, "reportfromML");

            // MongoDB에 저장된 보고서를 ReportFromMLRepo를 사용하여 조회, 보고서 리턴
            reportFromML = reportFromMLRepo.findById(reportIdFromML).orElse(null);
        }

        // 최종 보고서 생성
        String finalReport = null;
        if (response.get("isApk") == "true") {
            finalReport = reportMergeService.mergeReports(reportFromVT, reportFromML);
        } else {
            finalReport = reportMergeService.mergeReports(reportFromVT);
        }

        // 최종 보고서를 사용자에게 리턴 
        return finalReport;
    }
}
