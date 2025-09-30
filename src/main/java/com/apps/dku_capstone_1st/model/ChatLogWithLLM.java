package com.apps.dku_capstone_1st.model;

import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;
import lombok.Data;

@Data
@Document(collection = "chatlogwithLLM")
public class ChatLogWithLLM {
    
    @Id
    private String _id;
    private String date;
    private String from;
    private String text;
}
