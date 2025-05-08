package com.apps.dku_capstone_1st.model.originreportfromVT.embedded;

import lombok.Data;

@Data
public class AnalysisStats {
    private Integer confirmedTimeout;
    private Integer failure;
    private Integer harmless;
    private Integer malicious;
    private Integer suspicious;
    private Integer timeout;
    private Integer typeUnsupported;
    private Integer undetected;
}