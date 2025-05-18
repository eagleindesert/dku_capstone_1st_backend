package com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoFE.embedded;

import lombok.Data;
import java.util.List;

@Data
public class CrowdsourcedIdsResult {
    private List<AlertContext> alertContext;
    private String alertSeverity;
    private String ruleCategory;
    private String ruleId;
    private String ruleMsg;
    private String ruleSource;
    
    @Data
    public static class AlertContext {
        private String destIp;
        private Integer destPort;
        private String hostname;
        private String protocol;
        private String srcIp;
        private Integer srcPort;
        private String url;
    }
}