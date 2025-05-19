package com.apps.dku_capstone_1st.service.mainservice2;

import org.springframework.stereotype.Service;

import com.apps.dku_capstone_1st.model.ChatLogWithLLM;
import com.apps.dku_capstone_1st.repository.ChatLogWithLLMRepo;
import com.apps.dku_capstone_1st.service.ReportSaveService;

// 채팅 기능을 위한 서비스
@Service
public class MainService2 {

    private ChatFromLLMService chatFromLLMService;
    private ChatManageService chatManageService;
    private ReportSaveService reportSaveService;
    private ChatLogWithLLMRepo chatLogWithLLMRepo;

    public MainService2(ChatFromLLMService chatFromLLMService, ChatManageService chatManageService,
            ReportSaveService reportSaveService, ChatLogWithLLMRepo chatLogWithLLMRepo) {
        this.chatLogWithLLMRepo = chatLogWithLLMRepo;
        this.reportSaveService = reportSaveService;
        this.chatManageService = chatManageService;
        this.chatFromLLMService = chatFromLLMService;

    }

    public String mainService2Logic(String id, String message) {

        String responseOfLLM = chatFromLLMService.chatWithLLM(id, message);

        String editedChat = chatManageService.editChat(message);

        String savedChatId = reportSaveService.saveFileReport(editedChat, "chatlogwithLLM");

        ChatLogWithLLM chatLogWithLLM = chatLogWithLLMRepo.findById(savedChatId).orElse(null);

        System.out.println(chatLogWithLLM);

        return responseOfLLM;
    }
}
