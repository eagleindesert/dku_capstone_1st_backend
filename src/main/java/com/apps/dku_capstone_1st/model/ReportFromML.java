package com.apps.dku_capstone_1st.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;

@Data
@Document(collection = "reportfromML")
public class ReportFromML {
    @Id
    private String _id; // 자동 생성되는 MongoDB ID
    private double probability;
    private String result;
}
