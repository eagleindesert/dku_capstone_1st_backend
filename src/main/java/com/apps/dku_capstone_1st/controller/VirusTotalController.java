package com.apps.dku_capstone_1st.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.apps.dku_capstone_1st.service.mainservice1.ReportFromVTService;

import java.io.IOException;

@RestController
@RequestMapping("/api/virustotal")
//테스트용 컨트롤러
public class VirusTotalController {

    private ReportFromVTService virusTotalService;

    public VirusTotalController(ReportFromVTService virusTotalService) {
        this.virusTotalService = virusTotalService;
    }

    @GetMapping("/files/{fileId}")
    public ResponseEntity<String> getFileReport(@PathVariable("fileId") String fileId) {
        try {
            String report = virusTotalService.getFileReport(fileId);
            return ResponseEntity.ok(report);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Error fetching report: " + e.getMessage());
        }
    }
}