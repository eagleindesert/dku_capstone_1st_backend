package com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoLLM;

import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.apps.dku_capstone_1st.config.jackson.CustomAnalysisResultMapSerializer;
import com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoLLM.embedded.AnalysisStats;
import com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoLLM.embedded.AndroGuard;
import com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoLLM.embedded.EnginesList;
import com.apps.dku_capstone_1st.model.reportfromVT.shared.AnalysisResult;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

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
    @JsonInclude(JsonInclude.Include.NON_NULL) // null 필드는 JSON에 포함되지 않음
    public static class Attributes {
        private AndroGuard androguard;

        @Field("last_analysis_results")
        @JsonSerialize(using = CustomAnalysisResultMapSerializer.class) // 커스텀 시리얼라이저 사용
        private Map<String, AnalysisResult> lastAnalysisResults; 

        @Field("last_analysis_stats")
        private AnalysisStats lastAnalysisStats;
    }
}