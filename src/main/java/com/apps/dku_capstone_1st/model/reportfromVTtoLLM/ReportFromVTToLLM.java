package com.apps.dku_capstone_1st.model.reportfromVTtoLLM;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.apps.dku_capstone_1st.model.reportfromVTtoLLM.embedded.EnginesList;

import lombok.Data;

@Data
@Document(collection = "vtapireports")
public class ReportFromVTToLLM {
    @Id
    private String _id; // 자동 생성되는 MongoDB ID
    private ReportData data;

    @Data
    public static class ReportData {
        @Field("id")
        private String id;
        private Attributes attributes;
    }

    @Data
    public static class Attributes {
        private EnginesList lastAnalysisResults;
    }
}
