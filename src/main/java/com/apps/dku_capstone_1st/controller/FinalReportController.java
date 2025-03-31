package com.apps.dku_capstone_1st.controller;

import org.bson.Document;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.apps.dku_capstone_1st.model.vtoriginreport.VtoriginReport;
import com.apps.dku_capstone_1st.repository.VtOriginReportRepo;
import com.apps.dku_capstone_1st.service.FinalReportService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/json")
public class FinalReportController {

    private FinalReportService jsonService;
    private VtOriginReportRepo scanResultRepository;

    public FinalReportController(FinalReportService jsonService, VtOriginReportRepo scanResultRepository) {
        this.jsonService = jsonService;
        this.scanResultRepository = scanResultRepository;
    }

    // 모든 스캔 결과 조회
    @GetMapping("/scanresults")
    public ResponseEntity<List<VtoriginReport>> getAllScanResults() {
        List<VtoriginReport> scanResults = jsonService.findAllDocuments();
        return ResponseEntity.ok(scanResults);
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