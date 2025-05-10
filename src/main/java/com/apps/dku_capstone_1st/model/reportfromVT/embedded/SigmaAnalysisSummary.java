package com.apps.dku_capstone_1st.model.reportfromVT.embedded;

import lombok.Data;

@Data
public class SigmaAnalysisSummary {
    private Integer critical;
    private Integer high;
    private Integer low;
    private Integer medium;
}