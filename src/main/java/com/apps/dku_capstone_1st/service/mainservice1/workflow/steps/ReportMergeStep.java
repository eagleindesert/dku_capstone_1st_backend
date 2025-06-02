package com.apps.dku_capstone_1st.service.mainservice1.workflow.steps;

import org.bson.Document;
import org.springframework.stereotype.Component;

import com.apps.dku_capstone_1st.model.ReportFromLLM;
import com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoFE.ReportFromVTToFE;
import com.apps.dku_capstone_1st.service.mainservice1.ReportMergeService;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.AnalysisContext;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.AnalysisException;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.AnalysisStep;

/**
 * 최종 보고서 생성 단계
 */
@Component
public class ReportMergeStep implements AnalysisStep<Void, Document> {
    
    private final ReportMergeService reportMergeService;
    
    public ReportMergeStep(ReportMergeService reportMergeService) {
        this.reportMergeService = reportMergeService;
    }
    
    @Override
    public Document execute(Void input, AnalysisContext context) throws AnalysisException {
        try {
            ReportFromVTToFE reportFromVTToFE = context.get(AnalysisContext.Keys.VT_FE_REPORT, ReportFromVTToFE.class);
            ReportFromLLM reportFromLLM = context.get(AnalysisContext.Keys.LLM_REPORT, ReportFromLLM.class);
            
            if (reportFromVTToFE == null) {
                throw new AnalysisException(getStepName(), "VirusTotal FE 보고서가 컨텍스트에 없습니다");
            }
            
            if (reportFromLLM == null) {
                throw new AnalysisException(getStepName(), "LLM 보고서가 컨텍스트에 없습니다");
            }
            
            return reportMergeService.mergeReports(reportFromVTToFE, reportFromLLM);
        } catch (Exception e) {
            throw new AnalysisException(getStepName(), "보고서 병합 실패", e);
        }
    }
    
    @Override
    public String getStepName() {
        return "REPORT_MERGE";
    }
}
