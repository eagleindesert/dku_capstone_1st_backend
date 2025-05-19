package com.apps.dku_capstone_1st.model;

import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;
import lombok.Data;

@Data
@Document(collection = "chatlogwithLLM")
public class ChatLogWithLLM {

    // 세션, 즉 회원 세션을 구분하기 위한 ID는 아직 미구현
    @Id
    private String _id;
    private String date;
    private String from;
    private String text;
}
