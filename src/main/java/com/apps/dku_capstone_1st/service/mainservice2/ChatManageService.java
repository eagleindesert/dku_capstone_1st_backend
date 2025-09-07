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

    /**
     * 기본 채팅 저장 메서드 (기존 호환성 유지)
     */
    public ChatLogWithLLM saveChat(String date, String from, String text) {
        return saveChat(date, from, text, null);
    }
    
    /**
     * 세션 ID와 함께 채팅을 저장하는 메서드
     * 
     * @param date 날짜/시간
     * @param from 발신자 ("user", "system", "LLM")
     * @param text 메시지 내용
     * @param sessionId 세션 ID (옵션, 분석 결과 연동용)
     * @return 저장된 채팅 로그
     */
    public ChatLogWithLLM saveChat(String date, String from, String text, String sessionId) {
        ChatLogWithLLM chatLog = new ChatLogWithLLM();
        chatLog.setDate(date);
        chatLog.setFrom(from);
        chatLog.setText(text);
        
        // 필요시 sessionId를 텍스트에 포함하거나 별도 필드로 관리 가능
        // 현재는 간단히 텍스트에 메타데이터로 추가
        if (sessionId != null && !sessionId.trim().isEmpty()) {
            // 시스템 메시지인 경우에만 세션 ID 정보 포함
            if ("system".equals(from)) {
                chatLog.setText(text + "\n[세션ID: " + sessionId + "]");
            }
        }
        
        ChatLogWithLLM savedChatLog = chatLogWithLLMRepo.save(chatLog);
        return savedChatLog;
    }
}
