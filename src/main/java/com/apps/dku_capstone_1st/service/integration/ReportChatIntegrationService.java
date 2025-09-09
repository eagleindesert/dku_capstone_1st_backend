package com.apps.dku_capstone_1st.service.integration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.apps.dku_capstone_1st.service.mainservice2.ChatManageService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * MainService1(파일 분석)과 MainService2(채팅) 간의 통합을 담당하는 서비스
 * MongoDB 기반 세션 관리를 통해 분석 결과를 채팅 로그에 저장
 * 
 * 주요 기능:
 * - O(1) 성능의 세션 기반 채팅 관리
 * - MongoDB atomic 연산을 통한 메시지 추가
 * - 실시간 분석 진행 상황 업데이트
 */
@Service
public class ReportChatIntegrationService {

    private static final Logger logger = LoggerFactory.getLogger(ReportChatIntegrationService.class);
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private ChatManageService chatManageService;

    /**
     * 파일 분석 완료 후 최종 보고서를 채팅 세션에 저장
     * MongoDB의 atomic 연산을 통해 안전하게 메시지 추가
     * 
     * @param sessionId 세션 ID (O(1) 성능을 위한 키)
     * @param fileName 분석된 파일명
     * @param analysisResult 분석 결과 (JSON 문자열)
     * @param malwareDetected 악성코드 탐지 여부
     * @param fileHash 파일 해시값
     */
    public void saveFinalReportToChat(String sessionId, String fileName, 
                                     String analysisResult, boolean malwareDetected, String fileHash) {
        try {
            // 1. 세션 생성 또는 가져오기 - O(1) 성능!
            chatManageService.createOrGetSession(sessionId, fileName);
            
            // 2. 분석 시작 메시지
            String startMessage = String.format("📁 파일 분석을 시작합니다: %s", fileName);
            chatManageService.addMessage(sessionId, "system", startMessage, "analysis");
            
            // 3. 분석 결과 요약
            String summary = createAnalysisSummary(fileName, malwareDetected, analysisResult);
            chatManageService.addMessage(sessionId, "system", summary, "analysis_result");
            
            // 4. 상세 분석 결과 (JSON) - 한 번의 atomic 연산으로 추가
            if (analysisResult != null && !analysisResult.trim().isEmpty()) {
                String detailedResult = String.format("📊 상세 분석 결과:\n```json\n%s\n```", analysisResult);
                chatManageService.addMessage(sessionId, "system", detailedResult, "report");
            }
            
            // 5. 분석 완료 표시 - MongoDB의 atomic update
            chatManageService.markAnalysisCompleted(sessionId, fileHash);
            
            // 6. 완료 메시지
            String completionMessage = String.format("✅ 분석이 완료되었습니다. %s", 
                LocalDateTime.now().format(formatter));
            chatManageService.addMessage(sessionId, "system", completionMessage, "analysis");
            
            logger.info("분석 결과가 채팅 세션에 성공적으로 저장됨 - 세션: {}, 파일: {}", sessionId, fileName);
            
        } catch (Exception e) {
            logger.error("분석 결과를 채팅에 저장하는 중 오류 발생 - 세션: {}, 파일: {}, 오류: {}", 
                        sessionId, fileName, e.getMessage(), e);
            
            // 에러 발생시 에러 메시지를 채팅에 추가
            try {
                String errorMessage = String.format("❌ 분석 결과 저장 중 오류가 발생했습니다: %s", e.getMessage());
                chatManageService.addMessage(sessionId, "system", errorMessage, "error");
            } catch (Exception chatError) {
                logger.error("에러 메시지 저장도 실패: {}", chatError.getMessage());
            }
        }
    }

    /**
     * 분석 결과 요약 생성
     */
    private String createAnalysisSummary(String fileName, boolean malwareDetected, String analysisResult) {
        StringBuilder summary = new StringBuilder();
        summary.append("🔍 **분석 결과 요약**\n\n");
        summary.append(String.format("📄 파일명: %s\n", fileName));
        summary.append(String.format("🛡️ 악성코드 탐지: %s\n", malwareDetected ? "⚠️ 탐지됨" : "✅ 안전"));
        summary.append(String.format("⏰ 분석 시간: %s\n", LocalDateTime.now().format(formatter)));
        
        if (malwareDetected) {
            summary.append("\n🚨 **주의**: 이 파일에서 악성코드가 탐지되었습니다. 즉시 격리하고 추가 조치를 취하세요.");
        } else {
            summary.append("\n✅ 이 파일은 안전한 것으로 판단됩니다.");
        }
        
        return summary.toString();
    }

    /**
     * 채팅 히스토리를 분석 컨텍스트로 가져오기
     * MongoDB의 slice를 사용하여 효율적으로 최근 메시지만 가져옴
     * 
     * @param sessionId 세션 ID
     * @param maxMessages 최대 메시지 수
     * @return 채팅 히스토리 문자열
     */
    public String getChatHistoryForAnalysis(String sessionId, int maxMessages) {
        try {
            return chatManageService.getChatHistoryForLLM(sessionId, maxMessages);
        } catch (Exception e) {
            logger.error("채팅 히스토리 조회 실패 - 세션: {}, 오류: {}", sessionId, e.getMessage(), e);
            return "채팅 히스토리를 불러올 수 없습니다.";
        }
    }

    /**
     * 분석 진행 상황 업데이트 - 실시간 피드백
     */
    public void updateAnalysisProgress(String sessionId, String progressMessage) {
        try {
            chatManageService.addMessage(sessionId, "system", "🔄 " + progressMessage, "analysis");
            logger.debug("분석 진행 상황 업데이트: {} - {}", sessionId, progressMessage);
        } catch (Exception e) {
            logger.error("진행 상황 업데이트 실패: {}", e.getMessage(), e);
        }
    }

    /**
     * 5단계 분석 과정을 각각 채팅에 기록
     */
    public void logAnalysisStep(String sessionId, int stepNumber, String stepName, String result) {
        try {
            String stepMessage = String.format("📋 **Step %d: %s**\n%s", stepNumber, stepName, result);
            chatManageService.addMessage(sessionId, "system", stepMessage, "analysis");
        } catch (Exception e) {
            logger.error("분석 단계 로깅 실패: {}", e.getMessage(), e);
        }
    }

    /**
     * 호환성을 위한 기존 메서드 (deprecated)
     */
    @Deprecated
    public void saveFinalReportToChat(String sessionId, String fileName, 
                                     String analysisResult, boolean malwareDetected) {
        saveFinalReportToChat(sessionId, fileName, analysisResult, malwareDetected, null);
    }

    /**
     * FileAnalysisWorkflow에서 호출하는 기존 메서드와의 호환성을 위한 메서드
     * Document 형태의 분석 결과를 받아서 처리
     * 
     * @param finalReport MongoDB Document 형태의 최종 분석 보고서
     * @param sessionId 세션 ID
     */
    public void saveReportToChat(org.bson.Document finalReport, String sessionId) {
        try {
            if (finalReport == null) {
                logger.warn("분석 결과가 null입니다. 세션: {}", sessionId);
                return;
            }

            // Document에서 필요한 정보 추출
            String fileName = finalReport.getString("fileName");
            if (fileName == null) {
                fileName = "unknown_file";
            }

            // 악성코드 탐지 여부 확인
            boolean malwareDetected = false;
            if (finalReport.containsKey("virusTotalAnalysis")) {
                org.bson.Document vtAnalysis = finalReport.get("virusTotalAnalysis", org.bson.Document.class);
                if (vtAnalysis != null && vtAnalysis.containsKey("malicious")) {
                    int maliciousCount = vtAnalysis.getInteger("malicious", 0);
                    malwareDetected = maliciousCount > 0;
                }
            }

            // 파일 해시 추출
            String fileHash = finalReport.getString("fileHash");

            // JSON 형태로 변환
            String analysisResult = finalReport.toJson();

            // 새로운 메서드 호출
            saveFinalReportToChat(sessionId, fileName, analysisResult, malwareDetected, fileHash);

        } catch (Exception e) {
            logger.error("Document 형태 분석 결과 저장 중 오류 발생 - 세션: {}, 오류: {}", 
                        sessionId, e.getMessage(), e);
            
            // 기본 메시지라도 저장
            try {
                chatManageService.createOrGetSession(sessionId, "unknown_file");
                chatManageService.addMessage(sessionId, "system", 
                    "📊 파일 분석이 완료되었습니다. (상세 결과 표시 중 오류 발생)", "analysis");
            } catch (Exception chatError) {
                logger.error("기본 메시지 저장도 실패: {}", chatError.getMessage());
            }
        }
    }
}