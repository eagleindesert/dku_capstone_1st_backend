package com.apps.dku_capstone_1st.controller;

import org.bson.Document;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.apps.dku_capstone_1st.service.mainservice1.MainService1;

//파일 업로드 서비스를 위한 컨트롤러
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
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) throws Exception {
        Document report = mainService1.mainService1Logic(file);
        return ResponseEntity.ok(report);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleExceptions(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("오류 발생: " + ex.getMessage());
    }
}