/*package com.apps.dku_capstone_1st.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.apps.dku_capstone_1st.service.FileUploadService;
import com.apps.dku_capstone_1st.service.MainService1;

import java.util.HashMap;
import java.util.Map;

@Controller
public class FileUploadController {

    private MainService1 mainService1;

    public FileUploadController(MainService1 mainService1) {
        this.mainService1 = mainService1;
    }

    @GetMapping("/testupload") // 임시로 추가한 부분
    public String showUploadForm() {
        return "upload";
    }

    @PostMapping("/testupload")
    @ResponseBody
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();

        try {
            String report = mainService1.mainServiceLogic1(file);
            response.put("success", true);
            response.put("report", report);
            response.put("message", "파일 업로드 성공:zzz " + file.getOriginalFilename());
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            response.put("success", false);
            response.put("message", "파일 업로드 실패:zzz " + ex.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
    */