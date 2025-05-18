package com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoFE.embedded;

import lombok.Data;
import java.util.List;

@Data
public class SandboxVerdict {
    private String category;
    private Integer confidence;
    private List<String> malwareClassification;
    private List<String> malwareNames;
    private String sandboxName;
}