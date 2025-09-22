package com.apps.dku_capstone_1st.model;

import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;
import lombok.Data;

@Data
@Document(collection = "chatfromLLM")
public class ChatFromLLM {
    @Id
    private String _id;
    private String message;
}
