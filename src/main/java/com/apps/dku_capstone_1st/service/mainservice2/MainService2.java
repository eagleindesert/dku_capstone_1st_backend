package com.apps.dku_capstone_1st.service.mainservice2;

import org.springframework.stereotype.Service;

import com.apps.dku_capstone_1st.repository.ChatLogWithLLMRepo;
import com.apps.dku_capstone_1st.service.ReportSaveService;
import com.apps.dku_capstone_1st.util.TimeReturnUtil;

// 채팅 기능을 위한 서비스
@Service
public class MainService2 {

    private ChatFromLLMService chatFromLLMService;
    private ChatManageService chatManageService;
    private ReportSaveService reportSaveService;
    private ChatLogWithLLMRepo chatLogWithLLMRepo;
    private TimeReturnUtil timeReturnUtil;

    public MainService2(ChatFromLLMService chatFromLLMService, ChatManageService chatManageService,
            ReportSaveService reportSaveService, ChatLogWithLLMRepo chatLogWithLLMRepo,
            TimeReturnUtil timeReturnUtil) {
        this.timeReturnUtil = timeReturnUtil;
        this.chatLogWithLLMRepo = chatLogWithLLMRepo;
        this.reportSaveService = reportSaveService;
        this.chatManageService = chatManageService;
        this.chatFromLLMService = chatFromLLMService;

    }

    public String mainService2Logic(String id, String questionOfUser) {

        // 사용자의 질문을 DB에 저장
        chatManageService.saveChat(timeReturnUtil.getCurrentFormattedDateTime(), "user", questionOfUser);

        // LLM에 질문을 전송하여 답변을 받음
        String answerOfLLM = chatFromLLMService.chatWithLLM(id, questionOfUser);

        // LLM의 답변을 DB에 저장
        chatManageService.saveChat(timeReturnUtil.getCurrentFormattedDateTime(), "LLM", answerOfLLM);

        // LLM 답변을 직접 반환 (새로운 세션 기반 시스템에서는 답변 텍스트를 바로 반환)
        return answerOfLLM;
    }
}
