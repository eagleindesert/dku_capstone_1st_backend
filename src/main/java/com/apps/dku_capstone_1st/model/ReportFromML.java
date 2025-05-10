package com.apps.dku_capstone_1st.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection = "originreportfromML")
public class ReportFromML {
    @Id
    private String _id; // 자동 생성되는 MongoDB ID
    private double probablity;
    private String result;
}
