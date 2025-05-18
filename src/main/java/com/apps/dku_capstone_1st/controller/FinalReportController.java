package com.apps.dku_capstone_1st.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoFE.ReportFromVTToFE;
import com.apps.dku_capstone_1st.repository.ReportFromVTToFERepo;
import com.apps.dku_capstone_1st.service.ReportSearchFromVTRepoService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/json")
public class FinalReportController {

    private ReportSearchFromVTRepoService finalReportService;
    private ReportFromVTToFERepo vtOriginReportRepo;

    public FinalReportController(ReportSearchFromVTRepoService jsonService, ReportFromVTToFERepo scanResultRepository) {
        this.finalReportService = jsonService;
        this.vtOriginReportRepo = scanResultRepository;
    }

    // 모든 스캔 결과 조회
    @GetMapping("/scanresults")
    public ResponseEntity<List<ReportFromVTToFE>> getAllScanResults() {
        List<ReportFromVTToFE> scanResults = finalReportService.findAllDocuments();
        return ResponseEntity.ok(scanResults);
    }

    // 특정 스캔 결과 조회
    @GetMapping("/scanresults/{id}")
    public ResponseEntity<ReportFromVTToFE> getScanResultById(@PathVariable("id") String id) {
        ReportFromVTToFE scanResult = finalReportService.findDocumentById(id);
        return ResponseEntity.ok(scanResult);
    }

    // 특정 스캔 결과의 필드의 값을 수정하거나, 새로운 필드와 그 값을 추가
    @PostMapping("/add/{id}")
    public ResponseEntity<String> addFieldToScanResult(@PathVariable("id") String id, @RequestBody Map<String, String> field) {
        String fieldName = field.keySet().iterator().next(); // 첫 번째 키를 가져옴
        String fieldValue = field.get(fieldName); // 해당 키의 값을 가져옴

        vtOriginReportRepo.addAttributeField(id, fieldName, fieldValue);
        return ResponseEntity.ok("Field added successfully: " + fieldName + " = " + fieldValue);
    }

    /**
     * 에러 처리를 위한 예외 핸들러
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleExceptions(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("오류 발생: " + ex.getMessage());
    }
}