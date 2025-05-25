package com.apps.dku_capstone_1st.service.mainservice2;

import org.springframework.stereotype.Service;

import com.apps.dku_capstone_1st.model.ChatLogWithLLM;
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

        String savedChatId = chatManageService.saveChat(timeReturnUtil.getCurrentFormattedDateTime(), "user", questionOfUser);

        String answerOfLLM = chatFromLLMService.chatWithLLM(id, questionOfUser);

        savedChatId = chatManageService.saveChat(timeReturnUtil.getCurrentFormattedDateTime(), "LLM", answerOfLLM);

        return answerOfLLM;
    }
}
