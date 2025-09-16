package com.apps.dku_capstone_1st.service.mainservice1.workflow.steps;

import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoFE.ReportFromVTToFE;
import com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoLLM.ReportFromVTToLLM;
import com.apps.dku_capstone_1st.service.ReportSaveService;
import com.apps.dku_capstone_1st.service.mainservice1.ReportFromVTService;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.AnalysisContext;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.AnalysisException;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.AnalysisStep;

/**
 * VirusTotal 분석 단계
 */
@Component
public class VirusTotalAnalysisStep implements AnalysisStep<String, String> {

    private final ReportFromVTService virusTotalService;
    private final ReportSaveService reportSaveService;
    private final MongoTemplate mongoTemplate;

    public VirusTotalAnalysisStep(
            ReportFromVTService virusTotalService,
            ReportSaveService reportSaveService,
            MongoTemplate mongoTemplate) {
        this.virusTotalService = virusTotalService;
        this.reportSaveService = reportSaveService;
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public String execute(String fileHash, AnalysisContext context) throws AnalysisException {
        try {
            // VirusTotal API 호출
            String responseFromVT = virusTotalService.getFileReport(fileHash);

            // MongoDB에 저장
            Document rawReportFromVT = reportSaveService.saveFileReport(responseFromVT, "vtapireports");

            // rawReportFromVT의 PK 추출
            String reportId = rawReportFromVT.get("_id").toString();

            /*
             * id 추출
             * Object reportId = rawReportFromVT.get("_id");
             * System.out.println("VirusTotal Report ID: " + reportId);
             */

            // 컨텍스트에 저장
            context.put(AnalysisContext.Keys.VT_RAW_REPORT, rawReportFromVT);

            // FE용 형식으로 변환
            ReportFromVTToFE reportFromVTToFE = mongoTemplate.getConverter()
                    .read(ReportFromVTToFE.class, rawReportFromVT);
            context.put(AnalysisContext.Keys.VT_FE_REPORT, reportFromVTToFE);

            // LLM용 형식으로 변환
            ReportFromVTToLLM reportFromVTToLLM = mongoTemplate.getConverter()
                    .read(ReportFromVTToLLM.class, rawReportFromVT);
            context.put(AnalysisContext.Keys.VT_LLM_REPORT, reportFromVTToLLM);

            return reportId;
        } catch (Exception e) {
            throw new AnalysisException(getStepName(), "VirusTotal 분석 실패", e);
        }
    }

    @Override
    public String getStepName() {
        return "VIRUSTOTAL_ANALYSIS";
    }
}
