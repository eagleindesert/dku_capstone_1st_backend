package com.apps.dku_capstone_1st.service.mainservice1;

import java.util.Map;

import org.bson.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.apps.dku_capstone_1st.model.ReportFromLLM;
import com.apps.dku_capstone_1st.model.reportfromML.ReportFromML;
import com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoFE.ReportFromVTToFE;
import com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoLLM.ReportFromVTToLLM;
import com.apps.dku_capstone_1st.repository.ReportFromLLMRepo;
import com.apps.dku_capstone_1st.repository.ReportFromMLRepo;
import com.apps.dku_capstone_1st.repository.ReportFromVTToFERepo;
import com.apps.dku_capstone_1st.repository.ReportFromVTToLLMRepo;
import com.apps.dku_capstone_1st.service.ReportSaveService;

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
    private ReportFromLLMService reportFromLLMService;
    private ReportFromLLMRepo reportFromLLMRepo;

    public MainService1(FileUploadService fileUploadService, ReportFromVTService virusTotalService,
            FileHashService fileHashService, ReportSaveService reportSaveService,
            ReportFromMLService reportFromMLService, ReportFromMLRepo reportFromMLRepo,
            ReportFromVTToFERepo reportFromVTRepo, ReportMergeService reportMergeService,
            ReportFromVTToLLMRepo reportFromVTToLLMRepo, ReportFromLLMService reportFromLLMService,
            ReportFromLLMRepo reportFromLLMRepo) {
        this.fileUploadService = fileUploadService;
        this.virusTotalService = virusTotalService;
        this.fileHashService = fileHashService;
        this.reportSaveService = reportSaveService;
        this.reportFromMLService = reportFromMLService;
        this.reportFromMLRepo = reportFromMLRepo;
        this.reportFromVTToFERepo = reportFromVTRepo;
        this.reportMergeService = reportMergeService;
        this.reportFromVTToLLMRepo = reportFromVTToLLMRepo;
        this.reportFromLLMService = reportFromLLMService;
        this.reportFromLLMRepo = reportFromLLMRepo;
    }

    // FinalReport를 리턴하는 메인 로직
    public Document mainService1Logic(MultipartFile file) throws Exception {

        // 파일 업로드 후 디렉토리에 저장, 파일 이름 리턴
        Map<String, String> response = fileUploadService.storeFile(file);

        // FileHashService를 사용하여 파일 해시값 계산, SHA-256 해시값 리턴
        String fileHash = fileHashService.calculateSHA256Hash(response.get("fileName"));

        // VirusTotalService를 사용하여 파일 해시값을 VirusTotal에 전송하고 보고서 받음
        String responseFromVT = virusTotalService.getFileReport(fileHash);

        // ReportSaveService를 사용하여 보고서를 MongoDB에 저장, 보고서의 ObjectId 리턴
        String reportIdFromVT = reportSaveService.saveFileReport(responseFromVT, "vtapireports");

        // MongoDB에 저장된 보고서를 ReportFromVTToFERepo를 사용하여 조회, 보고서 리턴
        ReportFromVTToFE reportFromVTToFE = reportFromVTToFERepo.findById(reportIdFromVT).orElse(null);

        /* // ML 로직, 파일이 apk 파일이면 발생되는 추가 로직
        ReportFromML reportFromML = null;
        if ("true".equals(response.get("isApk"))) {

            // 머신러닝 모델에 전송하고 보고서 받음
            String responseFromML = reportFromMLService.getReportFromML(response.get("fileName"));

            // ReportSaveService를 사용하여 머신러닝 모델에서 받은 보고서를 MongoDB에 저장, 보고서의 ObjectId 리턴
            String reportIdFromML = reportSaveService.saveFileReport(responseFromML, "reportfromML");

            // MongoDB에 저장된 보고서를 ReportFromMLRepo를 사용하여 조회, 보고서 리턴
            reportFromML = reportFromMLRepo.findById(reportIdFromML).orElse(null);
        } */

        // LLM 모델 로직, 우선적으로 apk일 때만 발생하도록 설정
        ReportFromLLM reportFromLLM = null;
        if ("true".equals(response.get("isApk"))) {

            // apk 파일과 VirusTotal에서 받은 보고서를 LLM 모델에 전송하고 보고서 받음
            String responseFromLLM = reportFromLLMService.getReportFromLLM(response.get("fileName"),
                    reportFromVTToLLMRepo.findById(reportIdFromVT).orElse(null));

            // ReportSaveService를 사용하여 LLM 모델에서 받은 보고서를 MongoDB에 저장, 보고서의 ObjectId 리턴
            String reportIdFromLLM = reportSaveService.saveFileReport(responseFromLLM, "reportfromLLM");

            // MongoDB에 저장된 보고서를 ReportFromLLMRepo를 사용하여 조회, 보고서 리턴
            reportFromLLM = reportFromLLMRepo.findById(reportIdFromLLM).orElse(null);
        }

        // 최종 보고서 생성
        Document finalReport = null;
        if ("true".equals(response.get("isApk"))) {
            finalReport = reportMergeService.mergeReports(reportFromVTToFE, reportFromLLM);
        } else {
            finalReport = reportMergeService.mergeReports(reportFromVTToFE);
        }

        // 최종 보고서를 사용자에게 리턴
        return finalReport;
    }
}
