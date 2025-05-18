package com.apps.dku_capstone_1st.model;

import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;
import lombok.Data;


@Data
@Document(collection = "reportfromLLM")
public class ReportFromLLM {
    @Id
    private String _id; // 자동 생성되는 MongoDB ID

    String report;
}
