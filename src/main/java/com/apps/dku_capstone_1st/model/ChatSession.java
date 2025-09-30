package com.apps.dku_capstone_1st.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

@Document(collection = "chat_sessions")
@Data
public class ChatSession {
    @Id
    private String sessionId; // 세션ID가 바로 _id가 되어 O(1) 조회!

    private String fileName;
    private String fileHash;
    private String PK_ReportFromVT;
    private String PK_ReportFromLLM;
    private LocalDateTime createdAt;
    private LocalDateTime lastMessageAt;
    private String status; // "active", "completed", "archived"
    private Long messageIdCounter = 0L; // 메시지 ID 자동 증가를 위한 카운터

    // 모든 메시지를 배열로 저장 - 한 번의 쿼리로 모든 채팅!
    private List<ChatMessage> messages = new ArrayList<>();

    @Data
    public static class ChatMessage {
        private Long messageId; // 메시지 고유 ID (자동 증가)
        private LocalDateTime timestamp;
        private String sender; // "user", "system", "llm"
        private String content;
        private String messageType; // "text", "analysis_result", "file_upload"

        public ChatMessage() {
        }

        public ChatMessage(String sender, String content, String messageType) {
            this.timestamp = LocalDateTime.now();
            this.sender = sender;
            this.content = content;
            this.messageType = messageType;
        }

        // Lombok이 제대로 작동하지 않을 경우를 대비한 명시적 getter들
        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        public String getSender() {
            return sender;
        }

        public String getContent() {
            return content;
        }

        public String getMessageType() {
            return messageType;
        }
        
        public Long getMessageId() {
            return messageId;
        }
        
        public void setMessageId(Long messageId) {
            this.messageId = messageId;
        }
    }

    public ChatSession() {
        this.createdAt = LocalDateTime.now();
        this.lastMessageAt = LocalDateTime.now();
        this.status = "active";
    }

    public ChatSession(String sessionId, String fileName, String PK_ReportFromVT, String PK_ReportFromLLM) {
        this();
        this.sessionId = sessionId;
        this.fileName = fileName;
        this.PK_ReportFromVT = PK_ReportFromVT;
        this.PK_ReportFromLLM = PK_ReportFromLLM;
    }

    public void addMessage(String sender, String content, String messageType) {
        messages.add(new ChatMessage(sender, content, messageType));
        this.lastMessageAt = LocalDateTime.now();
    }

    // Lombok이 제대로 작동하지 않을 경우를 대비한 명시적 getter
    public List<ChatMessage> getMessages() {
        return messages;
    }
}
