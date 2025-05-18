package com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoLLM.embedded;

import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;

@Data
public class AnalysisStats {
    private int malicious;
    private int suspicious;
    private int undetected;
    private int harmless;
    private int timeout;
    @Field("confirmed-timeout")
    private int confirmedTimeout;
    private int failure;
    @Field("type-unsupported")
    private int typeUnsupported;
}
