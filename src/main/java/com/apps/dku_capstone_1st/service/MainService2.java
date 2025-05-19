package com.apps.dku_capstone_1st.service;

import org.springframework.stereotype.Service;

// 채팅 기능을 위한 서비스
@Service
public class MainService2 {

    private ChatFromLLMService chatFromLLMService;

    public MainService2(ChatFromLLMService chatFromLLMService) {
        this.chatFromLLMService = chatFromLLMService;
    }   

    public String mainService2Logic(String id, String message) {
        return chatFromLLMService.chatWithLLM(id, message);
    }
}
