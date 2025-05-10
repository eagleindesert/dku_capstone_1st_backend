package com.apps.dku_capstone_1st.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.apps.dku_capstone_1st.model.reportfromVT.ReportFromVT;
import com.apps.dku_capstone_1st.repository.ReportFromVTRepo;
import com.apps.dku_capstone_1st.service.ReportFromMLService;
import com.apps.dku_capstone_1st.service.ReportSaveService;

@RestController
@RequestMapping("/debug1")
public class DebugController1 {
    ReportFromMLService reportFromMLService;
    ReportFromVTRepo finalReportRepo;
    ReportSaveService reportSaveService;

    public DebugController1(ReportFromMLService reportFromMLService, ReportFromVTRepo finalReportRepo,
            ReportSaveService reportSaveService) {
        this.reportFromMLService = reportFromMLService;
        this.finalReportRepo = finalReportRepo;
        this.reportSaveService = reportSaveService;
    }

    @GetMapping("/1")
    @ResponseBody
    public ResponseEntity<?> uploadFile() {
        String response = reportFromMLService.getReportFromML(
                "1f0dcd15-204a-4c2a-94a9-bb1440fa0425_aim.crewlink_2A78EE65EE9AEADC89E7747BAFB81083.apk");
        reportSaveService.saveFileReport(response, "reportfromML");
        return ResponseEntity.ok("Debug1 Success\n");
    }

    @GetMapping("/2")
    @ResponseBody
    public ResponseEntity<?> checkIfUploaded() {
        List<ReportFromVT> response = finalReportRepo.findAll();
        return ResponseEntity.ok(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleExceptions(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("오류 발생: " + ex.getMessage());
    }
}
