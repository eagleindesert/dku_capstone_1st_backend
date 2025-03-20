package com.apps.dku_capstone_1st.controller;

import com.apps.dku_capstone_1st.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
public class FileUploadController {

    @Autowired
    private FileStorageService fileStorageService;

    @GetMapping("/testUpload")   //임시로 추가한 부분
    public String showUploadForm() {
        return "upload";
    }

    @PostMapping("/upload")
    @ResponseBody
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String fileName = fileStorageService.storeFile(file);
            response.put("success", true);
            response.put("fileName", fileName);
            response.put("message", "파일 업로드 성공: " + file.getOriginalFilename());
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            response.put("success", false);
            response.put("message", "파일 업로드 실패: " + ex.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}