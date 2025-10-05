package com.apps.dku_capstone_1st.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.apps.dku_capstone_1st.model.ChatSession;
import com.apps.dku_capstone_1st.model.ReportFromLLM;
import com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoFE.ReportFromVTToFE;
import com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoLLM.ReportFromVTToLLM;
import com.apps.dku_capstone_1st.repository.ChatSessionRepository;
import com.apps.dku_capstone_1st.repository.ReportFromLLMRepo;
import com.apps.dku_capstone_1st.repository.ReportFromVTToFERepo;
import com.apps.dku_capstone_1st.repository.ReportFromVTToLLMRepo;
import com.apps.dku_capstone_1st.service.ReportSaveService;
import com.apps.dku_capstone_1st.service.mainservice1.ReportFromLLMService;
import com.apps.dku_capstone_1st.service.mainservice1.ReportFromMLService;
import com.apps.dku_capstone_1st.service.mainservice2.ChatFromLLMService;


import okhttp3.Response;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/debug1")
public class DebugController1 {
    ReportFromMLService reportFromMLService;
    ReportFromVTToFERepo reportFromVTToFERepo;
    ReportFromVTToLLMRepo reportFromVTToLLMRepo;
    ReportFromLLMRepo reportFromLLMRepo;
    ReportSaveService reportSaveService;
    ReportFromLLMService reportFromLLMService;
    ChatFromLLMService chatFromLLMService;
    ChatSessionRepository chatSessionRepository;

    public DebugController1(ReportFromMLService reportFromMLService, ReportFromVTToFERepo reportFromVTToFERepo,
            ReportSaveService reportSaveService, ReportFromVTToLLMRepo reportFromVTToLLMRepo,
            ReportFromLLMRepo reportFromLLMRepo, ReportFromLLMService reportFromLLMService,
            ChatFromLLMService chatFromLLMService, ChatSessionRepository chatSessionRepository) {
        this.chatFromLLMService = chatFromLLMService;
        this.reportFromMLService = reportFromMLService;
        this.reportFromVTToFERepo = reportFromVTToFERepo;
        this.reportSaveService = reportSaveService;
        this.reportFromVTToLLMRepo = reportFromVTToLLMRepo;
        this.reportFromLLMRepo = reportFromLLMRepo;
        this.reportFromLLMService = reportFromLLMService;
        this.chatSessionRepository = chatSessionRepository;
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
        List<ReportFromVTToFE> response = reportFromVTToFERepo.findAll();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/3")
    @ResponseBody
    public ResponseEntity<?> checkFile() {
        String response = reportFromMLService.getReportFromML(
                "fa54d10d-bef1-4bc9-82b5-ce4893358b39_com.wPremierCornerstoneRealtyAgentPortal_13436064_83AED230B6C8BC91B6AD53B0A0B9EAF7.apk");
        System.out.println(response);
        return ResponseEntity.ok("Debug1 Success\n");
    }

    @GetMapping("/4")
    @ResponseBody
    public ResponseEntity<?> checkFile2() {
        List<ReportFromVTToLLM> response = reportFromVTToLLMRepo.findAll();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/5")
    @ResponseBody
    public ResponseEntity<?> checkSpecVTToLLMDocument(@RequestParam String id) {
        Optional<ReportFromVTToLLM> response = reportFromVTToLLMRepo.findById(id);
        return ResponseEntity.ok(response.get());
    }   

    // @GetMapping("/6")
    /*
     * public ResponseEntity<?> addAttribute() {
     * String response = reportFromLLMService.getReportFromLLM(
     * "1a4b597c-6c7f-4abd-b912-86dc7f7a6d42_aim.crewlink_2A78EE65EE9AEADC89E7747BAFB81083.apk"
     * ,"d");
     * reportSaveService.saveFileReport(response, "reportfromLLM");
     * return ResponseEntity.ok(response);
     * }
     */

    @GetMapping("/7")
    @ResponseBody
    public ResponseEntity<?> checkFile4() {
        List<ReportFromLLM> response = reportFromLLMRepo.findAll();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/8")
    @ResponseBody
    public ResponseEntity<?> checkChat() {
        String response = chatFromLLMService.chatWithLLM("681ecfcc86c499350f051f47", "이 앱이 안전한가?");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/9")
    @ResponseBody
    public ResponseEntity<?> checkSpecChatSession(@RequestParam String sessionId){
        Optional<ChatSession> response = chatSessionRepository.findBySessionId(sessionId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/test-mock-llm")
    @ResponseBody
    public ResponseEntity<?> testMockLLM() {
        try {
            // Mock 데이터를 사용한 LLM 테스트
            String response = reportFromLLMService.getReportFromLLM(new ReportFromVTToLLM());
            return ResponseEntity.ok("🎭 Mock LLM 테스트 완료:\n" + response);
        } catch (Exception e) {
            return ResponseEntity.ok("❌ Mock LLM 테스트 실패: " + e.getMessage());
        }
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleExceptions(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("오류 발생: " + ex.getMessage());
    }
}
