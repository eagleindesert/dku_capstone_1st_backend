package com.apps.dku_capstone_1st.controller;

import com.apps.dku_capstone_1st.service.VirusTotalService;

import org.springframework.context.annotation.Bean;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api/virustotal")
public class VirusTotalController {

    private final VirusTotalService virusTotalService;

    public VirusTotalController(VirusTotalService virusTotalService) {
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