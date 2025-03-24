package com.apps.dku_capstone_1st.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder          // 빌더 패턴 자동 생성
public class VTApiReport {
    
    @Id
    private String id;
    
    private String name;
    private String email;
    private int age;
}