package com.apps.dku_capstone_1st.service.mainservice1.workflow;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.UUID;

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
import com.apps.dku_capstone_1st.service.integration.ReportChatIntegrationService;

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
    private final ReportChatIntegrationService reportChatIntegrationService;

    public FileAnalysisWorkflow(
            FileUploadStep fileUploadStep,
            HashCalculationStep hashCalculationStep,
            VirusTotalAnalysisStep virusTotalAnalysisStep,
            LLMAnalysisStep llmAnalysisStep,
            ReportMergeStep reportMergeStep,
            ReportChatIntegrationService reportChatIntegrationService) {
        this.fileUploadStep = fileUploadStep;
        this.hashCalculationStep = hashCalculationStep;
        this.virusTotalAnalysisStep = virusTotalAnalysisStep;
        this.llmAnalysisStep = llmAnalysisStep;
        this.reportMergeStep = reportMergeStep;
        this.reportChatIntegrationService = reportChatIntegrationService;
    }

    /**
     * 파일 분석 워크플로우를 실행합니다.
     * 
     * @param file 분석할 파일
     * @return 최종 분석 보고서
     * @throws AnalysisException 분석 과정에서 오류 발생 시
     */
    public Document executeAnalysis(MultipartFile file) throws AnalysisException {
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
            String PK_ReportFromVT = virusTotalAnalysisStep.execute(fileHash, context);

            // 4. LLM 분석
            logger.debug("단계 4: LLM 분석");
            String PK_ReportFromLLM = llmAnalysisStep.execute(null, context);

            // 5. 최종 보고서 생성
            logger.debug("단계 5: 최종 보고서 생성");
            Document finalReport = reportMergeStep.execute(null, context);

            // 6. 분석 결과를 채팅로그에 저장 (옵션, 에러가 발생해도 분석 결과는 반환)
            Document main1Report = null;
            try {
                logger.debug("단계 6: 분석 결과를 채팅로그에 저장");
                String sessionId = generateSessionId(originalFileName);
                main1Report = reportChatIntegrationService.saveReportToChat(finalReport, sessionId, originalFileName,
                        PK_ReportFromVT, PK_ReportFromLLM);
                logger.debug("채팅로그 저장 완료 - 세션ID: {}", sessionId);

            } catch (Exception chatError) {
                logger.warn("채팅로그 저장 중 오류 발생 (분석은 성공적으로 완료됨): {}", chatError.getMessage());
            }

            logger.info("파일 분석 워크플로우 완료: {}", originalFileName);
            return main1Report;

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

    /**
     * 시간 기반 고유 해시값으로 세션 ID를 생성합니다.
     * 현재 시간과 UUID를 조합하여 충돌 가능성이 거의 없는 고유한 세션 ID를 생성합니다.
     * 
     * @param fileName 원본 파일명 (로깅용, 해시 생성에는 사용되지 않음)
     * @return 생성된 세션 ID (예: "session_a1b2c3d4e5f6...")
     */
    private String generateSessionId(String fileName) {
        try {
            // 현재 시간 (나노초 정밀도)
            long currentTimeNanos = System.nanoTime();
            long currentTimeMillis = System.currentTimeMillis();

            // UUID 생성 (추가 고유성 보장)
            String uuid = UUID.randomUUID().toString();

            // 시간 + UUID + 파일명(옵션) 조합
            String combinedString = String.format("%d_%d_%s_%s",
                    currentTimeNanos, currentTimeMillis, uuid,
                    fileName != null ? fileName : "unknown");

            // SHA-256 해시 생성
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(combinedString.getBytes("UTF-8"));

            // 해시를 16진수 문자열로 변환 (앞 16자리만 사용)
            StringBuilder hexString = new StringBuilder();
            for (int i = 0; i < Math.min(8, hashBytes.length); i++) {
                String hex = Integer.toHexString(0xff & hashBytes[i]);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            String sessionId = "session_" + hexString.toString();
            logger.debug("세션 ID 생성: {} (파일: {})", sessionId, fileName);

            return sessionId;

        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException e) {
            // 해시 생성 실패 시 UUID 기반 대체 방법
            logger.warn("해시 기반 세션 ID 생성 실패, UUID 사용: {}", e.getMessage());
            return "session_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        }
    }
}
