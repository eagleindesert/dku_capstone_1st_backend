package com.apps.dku_capstone_1st.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.apps.dku_capstone_1st.service.mainservice2.MainService2;

import okhttp3.Response;

// 채팅 기능 서비스를 위한 컨트롤러
@Controller
public class MainService2Controller {

    private MainService2 mainService2;

    public MainService2Controller(MainService2 mainService2) {
        this.mainService2 = mainService2;
    }

    @PostMapping("/chat")
    public ResponseEntity<?> callMainService2(@RequestParam("id") String id, @RequestParam("message") String message) {
        String response = mainService2.mainService2Logic(id, message);
        return ResponseEntity.ok(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleExceptions(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("오류 발생: " + ex.getMessage());
    }
}