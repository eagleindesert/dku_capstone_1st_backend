package com.apps.dku_capstone_1st.service;

import org.springframework.stereotype.Service;

import com.apps.dku_capstone_1st.model.ReportFromLLM;
import com.apps.dku_capstone_1st.model.reportfromML.ReportFromML;
import com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoFE.ReportFromVTToFE;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class ReportMergeService {
    private ObjectMapper objectMapper;

    public ReportMergeService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String mergeReports(ReportFromVTToFE reportFromVT) throws Exception {
        String finalReport = "{" + "\"reportfromVT\":" + objectMapper.writeValueAsString(reportFromVT) + "}";
        return finalReport;
    }

    public String mergeReports(ReportFromVTToFE reportFromVT, ReportFromML reportFromML, ReportFromLLM reportFromLLM) throws Exception {
        String finalReport = "{" + "\"reportfromVT\":" + objectMapper.writeValueAsString(reportFromVT) + "," +
                "\"reportfromML\":" + objectMapper.writeValueAsString(reportFromML) + "," +
                "\"reportfromLLM\":" + objectMapper.writeValueAsString(reportFromLLM) + "}";
        return finalReport;
    }
}
