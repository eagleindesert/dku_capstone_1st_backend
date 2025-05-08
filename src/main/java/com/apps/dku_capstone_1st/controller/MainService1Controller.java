package com.apps.dku_capstone_1st.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.apps.dku_capstone_1st.model.originreportfromVT.OriginReportFromVT;
import com.apps.dku_capstone_1st.service.MainService1;

import java.util.HashMap;
import java.util.Map;

//메인 서비스를 관리하는 컨트롤러로 할 예정
@Controller
public class MainService1Controller {

    private MainService1 mainService1;

    public MainService1Controller(MainService1 mainService1) {
        this.mainService1 = mainService1;
    }

    @GetMapping("/upload") // 임시로 추가한 부분
    public String showUploadForm() {
        return "upload";
    }

    @PostMapping("/upload")
    @ResponseBody
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        try {
            OriginReportFromVT report = mainService1.mainServiceLogic1(file);
            return ResponseEntity.ok(report);
        } catch (Exception ex) {
            response.put("success", false);
            response.put("message", "파일 업로드 실패: " + ex.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}