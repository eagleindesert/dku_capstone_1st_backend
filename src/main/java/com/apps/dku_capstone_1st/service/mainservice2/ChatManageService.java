package com.apps.dku_capstone_1st.service.mainservice2;

import org.springframework.stereotype.Service;

import com.apps.dku_capstone_1st.service.ReportSaveService;

@Service
public class ChatManageService{
    public String editChat(String message) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"date\":\"").append(message).append("\"");
        sb.append("\"from\":\"").append(message).append("\"");
        sb.append("\"text\":\"").append(message).append("\"");
        sb.append("}");

        return sb.toString();
    }
}
