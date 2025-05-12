package com.apps.dku_capstone_1st.service;

import org.springframework.stereotype.Service;

import com.apps.dku_capstone_1st.model.ReportFromML;
import com.apps.dku_capstone_1st.model.reportfromVTtoFE.ReportFromVTtoFE;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class ReportMergeService {
    private ObjectMapper objectMapper;

    public ReportMergeService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String mergeReports(ReportFromVTtoFE reportFromVT) throws Exception {
        String finalReport = "{" + "\"reportfromVT\":" + objectMapper.writeValueAsString(reportFromVT) + "}";
        return finalReport;
    }

    public String mergeReports(ReportFromVTtoFE reportFromVT, ReportFromML reportFromML) throws Exception {
        String finalReport = "{" + "\"reportfromVT\":" + objectMapper.writeValueAsString(reportFromVT) + "," +
                "\"reportfromML\":" + objectMapper.writeValueAsString(reportFromML) + "}";
        return finalReport;
    }
}
