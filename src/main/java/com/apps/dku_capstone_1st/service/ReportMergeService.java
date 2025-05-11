package com.apps.dku_capstone_1st.service;

import org.springframework.stereotype.Service;

import com.apps.dku_capstone_1st.model.ReportFromML;
import com.apps.dku_capstone_1st.model.reportfromVT.ReportFromVT;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class ReportMergeService {
    private ObjectMapper objectMapper;

    public ReportMergeService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String mergeReports(ReportFromVT reportFromVT) throws Exception {
        String finalReport = "{" + "\"reportFromVT\":" + objectMapper.writeValueAsString(reportFromVT) + "}";
        return finalReport;
    }

    public String mergeReports(ReportFromVT reportFromVT, ReportFromML reportFromML) throws Exception {
        String finalReport = "{" + "\"reportFromVT\":" + objectMapper.writeValueAsString(reportFromVT) + "," +
                "\"reportFromML\":" + objectMapper.writeValueAsString(reportFromML) + "}";
        return finalReport;
    }
}
