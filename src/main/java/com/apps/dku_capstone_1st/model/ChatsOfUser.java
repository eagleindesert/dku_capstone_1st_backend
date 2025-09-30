package com.apps.dku_capstone_1st.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "chats_of_user")
@Data
public class ChatsOfUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;  // String으로 변경

    @Column(nullable = false)
    private String sessionId;  // 채팅 세션 ID

    @Column(nullable = false)
    private String fileName;   // 업로드된 파일명

    @Column(nullable = false)
    private java.time.LocalDateTime createdAt = java.time.LocalDateTime.now();
}