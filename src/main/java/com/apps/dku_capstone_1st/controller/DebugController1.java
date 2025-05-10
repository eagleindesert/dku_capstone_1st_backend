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

@RestController
@RequestMapping("/debug1")
public class DebugController1 {
    ReportFromMLService reportFromMLService;
    ReportFromVTRepo finalReportRepo;

    public DebugController1(ReportFromMLService reportFromMLService, ReportFromVTRepo finalReportRepo) {
        this.reportFromMLService = reportFromMLService;
        this.finalReportRepo = finalReportRepo;
    }

    @GetMapping("/1")
    @ResponseBody
    public ResponseEntity<?> uploadFile() {
        String response = reportFromMLService.getReportFromML("fb412844-d5cb-425e-ab73-b153f609eaa5_aim.crewlink_2A78EE65EE9AEADC89E7747BAFB81083.apk");
        return ResponseEntity.ok("Debug1 Success\n" + response);
    }

    @GetMapping("/2")
    @ResponseBody  
    public ResponseEntity<?> checkIfUploaded(){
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
