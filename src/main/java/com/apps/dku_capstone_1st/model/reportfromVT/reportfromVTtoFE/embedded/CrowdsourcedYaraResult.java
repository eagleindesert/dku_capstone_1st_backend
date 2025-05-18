package com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoFE.embedded;

import lombok.Data;

@Data
public class CrowdsourcedYaraResult {
    private String description;
    private Boolean matchInSubfile;
    private String ruleName;
    private String rulesetId;
    private String rulesetName;
    private String source;
}