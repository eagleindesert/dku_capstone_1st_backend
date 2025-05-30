package com.apps.dku_capstone_1st.service.mainservice2;

import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.apps.dku_capstone_1st.model.ChatLogWithLLM;
import com.apps.dku_capstone_1st.repository.ChatLogWithLLMRepo;

@Service
public class ChatManageService{

    @Autowired
    private ChatLogWithLLMRepo chatLogWithLLMRepo;

    public ChatLogWithLLM saveChat(String date, String from, String text) {
        ChatLogWithLLM chatLog = new ChatLogWithLLM();
        chatLog.setDate(date);
        chatLog.setFrom(from);
        chatLog.setText(text);
        
        ChatLogWithLLM savedChatLog = chatLogWithLLMRepo.save(chatLog);
        return savedChatLog;
    }
}
