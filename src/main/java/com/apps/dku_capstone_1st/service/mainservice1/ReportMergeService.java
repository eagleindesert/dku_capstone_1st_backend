package com.apps.dku_capstone_1st.service.mainservice1;

import org.springframework.stereotype.Service;
import org.bson.Document; // Added import

import com.apps.dku_capstone_1st.model.ReportFromLLM;
import com.apps.dku_capstone_1st.model.reportfromML.ReportFromML;
import com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoFE.ReportFromVTToFE;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map; // Added import

@Service
public class ReportMergeService {
    private ObjectMapper objectMapper;

    public ReportMergeService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Document mergeReports(ReportFromVTToFE reportFromVT) { // Changed return type and removed throws Exception
        Document finalReport = new Document();
        @SuppressWarnings("unchecked")
        Map<String, Object> reportFromVTMap = objectMapper.convertValue(reportFromVT, Map.class);
        finalReport.append("reportfromVT", new Document(reportFromVTMap));
        return finalReport;
    }

    public Document mergeReports(ReportFromVTToFE reportFromVT, ReportFromLLM reportFromLLM) { // Changed return type and removed throws Exception
        Document finalReport = new Document();
        @SuppressWarnings("unchecked")
        Map<String, Object> reportFromVTMap = objectMapper.convertValue(reportFromVT, Map.class);
        finalReport.append("reportfromVT", new Document(reportFromVTMap));

        @SuppressWarnings("unchecked")
        Map<String, Object> reportFromLLMMapp = objectMapper.convertValue(reportFromLLM, Map.class);
        finalReport.append("reportfromLLM", new Document(reportFromLLMMapp));
        return finalReport;
    }
}
