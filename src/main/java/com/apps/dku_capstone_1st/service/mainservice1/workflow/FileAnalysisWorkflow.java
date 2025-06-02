package com.apps.dku_capstone_1st.service.mainservice1.workflow;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.apps.dku_capstone_1st.service.mainservice1.workflow.steps.FileUploadStep;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.steps.HashCalculationStep;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.steps.LLMAnalysisStep;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.steps.ReportMergeStep;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.steps.VirusTotalAnalysisStep;

/**
 * 파일 분석 워크플로우를 관리하는 오케스트레이터
 */
@Service
public class FileAnalysisWorkflow {
    
    private static final Logger logger = LoggerFactory.getLogger(FileAnalysisWorkflow.class);
    
    private final FileUploadStep fileUploadStep;
    private final HashCalculationStep hashCalculationStep;
    private final VirusTotalAnalysisStep virusTotalAnalysisStep;
    private final LLMAnalysisStep llmAnalysisStep;
    private final ReportMergeStep reportMergeStep;
    
    public FileAnalysisWorkflow(
            FileUploadStep fileUploadStep,
            HashCalculationStep hashCalculationStep,
            VirusTotalAnalysisStep virusTotalAnalysisStep,
            LLMAnalysisStep llmAnalysisStep,
            ReportMergeStep reportMergeStep) {
        this.fileUploadStep = fileUploadStep;
        this.hashCalculationStep = hashCalculationStep;
        this.virusTotalAnalysisStep = virusTotalAnalysisStep;
        this.llmAnalysisStep = llmAnalysisStep;
        this.reportMergeStep = reportMergeStep;
    }
    
    /**
     * 파일 분석 워크플로우를 실행합니다.
     * 
     * @param file 분석할 파일
     * @return 최종 분석 보고서
     * @throws AnalysisException 분석 과정에서 오류 발생 시
     */    public Document executeAnalysis(MultipartFile file) throws AnalysisException {
        AnalysisContext context = new AnalysisContext();
        String originalFileName = file.getOriginalFilename();
        
        try {
            logger.info("파일 분석 워크플로우 시작: {}", originalFileName);
            
            // 1. 파일 업로드 (파일을 디스크에 저장)
            logger.debug("단계 1: 파일 업로드");
            fileUploadStep.execute(file, context);
            
            // 파일이 디스크에 저장되었으므로 MultipartFile 참조를 명시적으로 제거
            file = null; // GC가 더 빨리 수집할 수 있도록 도움
            
            // 2. 해시 계산 (디스크의 파일 사용)
            logger.debug("단계 2: 파일 해시 계산");
            String fileHash = hashCalculationStep.execute(null, context);
            
            // 3. VirusTotal 분석
            logger.debug("단계 3: VirusTotal 분석");
            virusTotalAnalysisStep.execute(fileHash, context);
            
            // 4. LLM 분석
            logger.debug("단계 4: LLM 분석");
            llmAnalysisStep.execute(null, context);
            
            // 5. 최종 보고서 생성
            logger.debug("단계 5: 최종 보고서 생성");
            Document finalReport = reportMergeStep.execute(null, context);
              logger.info("파일 분석 워크플로우 완료: {}", originalFileName);
            return finalReport;
            
        } catch (AnalysisException e) {
            logger.error("파일 분석 워크플로우 실패 [{}]: {}", e.getStepName(), e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            logger.error("파일 분석 워크플로우 예상치 못한 오류: {}", e.getMessage(), e);
            throw new AnalysisException("WORKFLOW", "예상치 못한 오류가 발생했습니다", e);
        } finally {
            // 컨텍스트 정리
            context.clear();
        }
    }
}
