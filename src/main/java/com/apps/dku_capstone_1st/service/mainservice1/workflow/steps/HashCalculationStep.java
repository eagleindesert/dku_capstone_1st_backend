package com.apps.dku_capstone_1st.service.mainservice1.workflow.steps;

import org.springframework.stereotype.Component;

import com.apps.dku_capstone_1st.service.mainservice1.FileHashService;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.AnalysisContext;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.AnalysisException;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.AnalysisStep;

/**
 * 파일 해시 계산 단계
 */
@Component
public class HashCalculationStep implements AnalysisStep<Void, String> {
    
    private final FileHashService fileHashService;
    
    public HashCalculationStep(FileHashService fileHashService) {
        this.fileHashService = fileHashService;
    }
    
    @Override
    public String execute(Void input, AnalysisContext context) throws AnalysisException {
        try {
            String fileName = context.get(AnalysisContext.Keys.FILE_NAME, String.class);
            if (fileName == null) {
                throw new AnalysisException(getStepName(), "파일명이 컨텍스트에 없습니다");
            }
            
            String fileHash = fileHashService.calculateSHA256Hash(fileName);
            context.put(AnalysisContext.Keys.FILE_HASH, fileHash);
            
            return fileHash;
        } catch (Exception e) {
            throw new AnalysisException(getStepName(), "파일 해시 계산 실패", e);
        }
    }
    
    @Override
    public String getStepName() {
        return "HASH_CALCULATION";
    }
}
