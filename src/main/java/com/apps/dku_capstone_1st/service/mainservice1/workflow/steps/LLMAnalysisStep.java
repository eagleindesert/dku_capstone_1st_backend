package com.apps.dku_capstone_1st.service.mainservice1.workflow.steps;

import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import com.apps.dku_capstone_1st.model.ReportFromLLM;
import com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoLLM.ReportFromVTToLLM;
import com.apps.dku_capstone_1st.service.ReportSaveService;
import com.apps.dku_capstone_1st.service.mainservice1.ReportFromLLMService;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.AnalysisContext;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.AnalysisException;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.AnalysisStep;

/**
 * LLM 분석 단계
 */
@Component
public class LLMAnalysisStep implements AnalysisStep<Void, String> {
    
    private final ReportFromLLMService reportFromLLMService;
    private final ReportSaveService reportSaveService;
    private final MongoTemplate mongoTemplate;
    
    public LLMAnalysisStep(
            ReportFromLLMService reportFromLLMService,
            ReportSaveService reportSaveService,
            MongoTemplate mongoTemplate) {
        this.reportFromLLMService = reportFromLLMService;
        this.reportSaveService = reportSaveService;
        this.mongoTemplate = mongoTemplate;
    }
    
    @Override
    public String execute(Void input, AnalysisContext context) throws AnalysisException {
        try {
            ReportFromVTToLLM reportFromVTToLLM = context.get(AnalysisContext.Keys.VT_LLM_REPORT, ReportFromVTToLLM.class);
            if (reportFromVTToLLM == null) {
                throw new AnalysisException(getStepName(), "VirusTotal LLM 보고서가 컨텍스트에 없습니다");
            }
            
            String fileName = context.get(AnalysisContext.Keys.FILE_NAME, String.class);
            String isApk = context.get(AnalysisContext.Keys.IS_APK, String.class);
            
            // APK 파일 여부에 따라 다른 방식으로 LLM 호출
            String responseFromLLM;
            if ("true".equals(isApk)) {
                responseFromLLM = reportFromLLMService.getReportFromLLM(fileName, reportFromVTToLLM);
            } else {
                responseFromLLM = reportFromLLMService.getReportFromLLM(reportFromVTToLLM);
            }
            
            // MongoDB에 저장
            Document rawReportFromLLM = reportSaveService.saveFileReport(responseFromLLM, "reportfromLLM");
            
            // rawReportFromLLM의 PK 추출
            String reportId = rawReportFromLLM.get("_id").toString();
            
            // context에 저장
            context.put(AnalysisContext.Keys.LLM_RAW_REPORT, rawReportFromLLM);
            
            // ReportFromLLM 형식으로 변환
            ReportFromLLM reportFromLLM = mongoTemplate.getConverter()
                .read(ReportFromLLM.class, rawReportFromLLM);
            context.put(AnalysisContext.Keys.LLM_REPORT, reportFromLLM);
            
            return reportId;
        } catch (Exception e) {
            throw new AnalysisException(getStepName(), "LLM 분석 실패", e);
        }
    }
    
    @Override
    public String getStepName() {
        return "LLM_ANALYSIS";
    }
}
