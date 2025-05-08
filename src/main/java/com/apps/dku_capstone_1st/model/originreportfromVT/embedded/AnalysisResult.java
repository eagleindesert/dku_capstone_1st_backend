package com.apps.dku_capstone_1st.model.originreportfromVT.embedded;

import lombok.Data;

@Data
public class AnalysisResult {
    private String category;
    private String engineName;
    private String engineUpdate;
    private String engineVersion;
    private String method;
    private String result;
    private String description; //바이러스에 대한 설명이 들어갈 것
} 