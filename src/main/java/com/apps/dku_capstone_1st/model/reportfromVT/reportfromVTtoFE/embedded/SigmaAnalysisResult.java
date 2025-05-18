package com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoFE.embedded;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class SigmaAnalysisResult {
    private String ruleTitle;
    private String ruleSource;
    private List<MatchContext> matchContext;
    private String ruleLevel;
    private String ruleDescription;
    private String ruleAuthor;
    private String ruleId;
    
    @Data
    public static class MatchContext {
        private Map<String, String> values;
    }
}