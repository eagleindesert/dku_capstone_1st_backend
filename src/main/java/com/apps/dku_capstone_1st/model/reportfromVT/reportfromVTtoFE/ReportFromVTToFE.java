package com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoFE;

import lombok.Data;

import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.apps.dku_capstone_1st.config.jackson.CustomAnalysisResultMapSerializer;
import com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoFE.embedded.AnalysisStats;
import com.apps.dku_capstone_1st.model.reportfromVT.shared.AnalysisResult;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@Data
@Document(collection = "vtapireports")
public class ReportFromVTToFE {

    @Id
    private String _id; // 자동 생성되는 MongoDB ID
    private ReportData data;

    @Data
    public static class ReportData {
        @Field("id")
        private String id_SHA256;
        /*
         * private String type;
         * private Links links;
         */

        private Attributes attributes;

        /*
         * @Data
         * public static class Links {
         * private String self;
         * }
         */
    }

    @Data
    public static class Attributes {
        // private Map<String, AnalysisResult> lastAnalysisResults; //Map이라 경로가 잘 안먹나 하는
        // 의심이 드는데, 이거 맞나? 모델을 손보자
        @Field("last_analysis_results")
        @JsonSerialize(using = CustomAnalysisResultMapSerializer.class) // 커스텀 시리얼라이저 사용
        private Map<String, AnalysisResult> lastAnalysisResults;

        @Field("last_analysis_stats")
        private AnalysisStats lastAnalysisStats;
        /*
         * private List<String> capabilitiesTags;
         * private Long creationDate;
         * private List<CrowdsourcedIdsResult> crowdsourcedIdsResults;
         * private CrowdsourcedIdsStats crowdsourcedIdsStats;
         * private List<CrowdsourcedYaraResult> crowdsourcedYaraResults;
         * private Boolean downloadable;
         * private Long firstSubmissionDate;
         * private Long lastAnalysisDate;
         * private AnalysisStats lastAnalysisStats;
         * private Long lastModificationDate;
         * private Long lastSubmissionDate;
         * private String meaningfulName;
         * private List<String> names;
         * private String permhash;
         * private Integer reputation;
         * private Map<String, SandboxVerdict> sandboxVerdicts;
         * private String md5;
         * private String sha1;
         * private String sha256;
         * private List<SigmaAnalysisResult> sigmaAnalysisResults;
         * private SigmaAnalysisStats sigmaAnalysisStats;
         * private Map<String, SigmaAnalysisSummary> sigmaAnalysisSummary;
         * private Long size;
         * private List<String> tags;
         * private Integer timesSubmitted;
         * private String tlsh;
         * private TotalVotes totalVotes;
         * private String typeDescription;
         * private String typeExtension;
         * private String typeTag;
         * private Integer uniqueSources;
         * private String vhash;
         */
    }
}
