package com.apps.dku_capstone_1st.service.mainservice1;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.apps.dku_capstone_1st.service.mainservice1.workflow.AnalysisException;
import com.apps.dku_capstone_1st.service.mainservice1.workflow.FileAnalysisWorkflow;

/**
 * 파일 분석을 위한 메인 서비스
 * 워크플로우 기반으로 리팩토링되어 단순한 진입점 역할을 수행합니다.
 */
@Service
public class MainService1 {
    
    private static final Logger logger = LoggerFactory.getLogger(MainService1.class);
    
    private final FileAnalysisWorkflow fileAnalysisWorkflow;
    
    /**
     * 생성자 주입
     * 
     * @param fileAnalysisWorkflow 파일 분석 워크플로우
     */
    public MainService1(FileAnalysisWorkflow fileAnalysisWorkflow) {
        this.fileAnalysisWorkflow = fileAnalysisWorkflow;
    }
    
    /**
     * 파일 분석 메인 로직
     * 기존의 복잡한 로직을 워크플로우로 위임하여 단순화했습니다.
     * 
     * @param file 분석할 파일
     * @return 최종 분석 보고서
     * @throws AnalysisException 분석 과정에서 오류 발생 시
     */
    public Document mainService1Logic(MultipartFile file) throws AnalysisException {
        if (file == null || file.isEmpty()) {
            throw new AnalysisException("VALIDATION", "업로드된 파일이 비어있습니다");
        }
        
        logger.info("파일 분석 요청: {} (크기: {} bytes)", 
                   file.getOriginalFilename(), file.getSize());
        
        try {
            Document result = fileAnalysisWorkflow.executeAnalysis(file);
            
            logger.info("파일 분석 완료: {}", file.getOriginalFilename());
            return result;
            
        } catch (AnalysisException e) {
            logger.error("파일 분석 실패: {} - {}", file.getOriginalFilename(), e.getMessage());
            throw e;
        }
    }
}
