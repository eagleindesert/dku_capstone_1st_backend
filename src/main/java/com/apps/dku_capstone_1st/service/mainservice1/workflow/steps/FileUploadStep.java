package com.apps.dku_capstone_1st.service.mainservice1.workflow.steps;

import java.util.Map;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.apps.dku_capstone_1st.service.mainservice1.FileUploadService;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.AnalysisContext;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.AnalysisException;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.AnalysisStep;

/**
 * 파일 업로드 처리 단계
 */
@Component
public class FileUploadStep implements AnalysisStep<MultipartFile, Void> {
    
    private final FileUploadService fileUploadService;
    
    public FileUploadStep(FileUploadService fileUploadService) {
        this.fileUploadService = fileUploadService;
    }
    
    @Override
    public Void execute(MultipartFile input, AnalysisContext context) throws AnalysisException {
        try {
            Map<String, String> response = fileUploadService.storeFile(input);
            
            context.put(AnalysisContext.Keys.FILE_NAME, response.get("fileName"));
            context.put(AnalysisContext.Keys.IS_APK, response.get("isApk"));
            
            return null;
        } catch (Exception e) {
            throw new AnalysisException(getStepName(), "파일 업로드 실패", e);
        }
    }
    
    @Override
    public String getStepName() {
        return "FILE_UPLOAD";
    }
}
