package com.apps.dku_capstone_1st.service.integration;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.apps.dku_capstone_1st.service.mainservice2.ChatManageService;
import com.apps.dku_capstone_1st.util.TimeReturnUtil;

/**
 * MainService1의 분석 결과를 MainService2의 채팅로그에 연동하는 통합 서비스
 */
@Service
public class ReportChatIntegrationService {
    
    private static final Logger logger = LoggerFactory.getLogger(ReportChatIntegrationService.class);
    
    private final ChatManageService chatManageService;
    private final TimeReturnUtil timeReturnUtil;
    
    public ReportChatIntegrationService(ChatManageService chatManageService, TimeReturnUtil timeReturnUtil) {
        this.chatManageService = chatManageService;
        this.timeReturnUtil = timeReturnUtil;
    }
    
    /**
     * 분석 완료된 최종 리포트를 채팅로그에 저장합니다.
     * 
     * @param finalReport MainService1에서 생성된 최종 분석 보고서
     * @param sessionId 채팅 세션 ID (옵션)
     * @return 저장된 채팅로그의 ID
     */
    public String saveReportToChat(Document finalReport, String sessionId) {
        try {
            logger.info("분석 보고서를 채팅로그에 저장 시작 - 세션ID: {}", sessionId);
            
            // Document를 읽기 쉬운 텍스트로 변환
            String reportText = convertDocumentToReadableText(finalReport);
            
            // 시스템 메시지로 채팅에 저장
            String currentTime = timeReturnUtil.getCurrentFormattedDateTime();
            var savedChat = chatManageService.saveChat(currentTime, "system", reportText, sessionId);
            
            logger.info("분석 보고서가 채팅로그에 성공적으로 저장되었습니다.");
            return savedChat != null ? "SUCCESS" : "FAILED";
            
        } catch (Exception e) {
            logger.error("분석 보고서를 채팅로그에 저장하는 중 오류 발생: {}", e.getMessage(), e);
            
            // 오류 발생시에도 기본 메시지 저장
            try {
                String currentTime = timeReturnUtil.getCurrentFormattedDateTime();
                chatManageService.saveChat(currentTime, "system", 
                    "파일 분석이 완료되었지만, 상세 보고서 표시 중 오류가 발생했습니다.");
                return "ERROR_HANDLED";
            } catch (Exception innerE) {
                logger.error("오류 메시지 저장 중에도 오류 발생: {}", innerE.getMessage(), innerE);
                throw new RuntimeException("채팅로그 저장 실패", innerE);
            }
        }
    }
    
    /**
     * MongoDB Document를 사용자가 읽기 쉬운 형태로 변환합니다.
     * 
     * @param document 변환할 Document
     * @return 읽기 쉬운 텍스트
     */
    private String convertDocumentToReadableText(Document document) {
        if (document == null) {
            return "분석 보고서를 생성할 수 없습니다.";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("📊 **파일 분석 완료**\n\n");
        
        try {
            // 기본 파일 정보 추출
            if (document.containsKey("fileInfo")) {
                Document fileInfo = document.get("fileInfo", Document.class);
                sb.append("📁 **파일 정보**\n");
                
                if (fileInfo.containsKey("fileName")) {
                    sb.append("• 파일명: ").append(fileInfo.getString("fileName")).append("\n");
                }
                if (fileInfo.containsKey("fileSize")) {
                    sb.append("• 파일크기: ").append(formatFileSize(fileInfo.getLong("fileSize"))).append("\n");
                }
                if (fileInfo.containsKey("fileHash")) {
                    String hash = fileInfo.getString("fileHash");
                    sb.append("• 해시값: ").append(hash != null && hash.length() > 16 ? 
                        hash.substring(0, 16) + "..." : hash).append("\n");
                }
                sb.append("\n");
            }
            
            // VirusTotal 분석 결과
            if (document.containsKey("virusTotalAnalysis")) {
                Document vtAnalysis = document.get("virusTotalAnalysis", Document.class);
                sb.append("🛡️ **VirusTotal 분석 결과**\n");
                
                if (vtAnalysis.containsKey("malicious")) {
                    int malicious = vtAnalysis.getInteger("malicious", 0);
                    int total = vtAnalysis.getInteger("total", 0);
                    sb.append("• 악성코드 탐지: ").append(malicious).append("/").append(total).append("\n");
                    
                    if (malicious > 0) {
                        sb.append("• ⚠️ **주의**: 악성코드가 탐지되었습니다!\n");
                    } else {
                        sb.append("• ✅ 악성코드가 탐지되지 않았습니다.\n");
                    }
                }
                sb.append("\n");
            }
            
            // LLM 분석 결과
            if (document.containsKey("llmAnalysis")) {
                Document llmAnalysis = document.get("llmAnalysis", Document.class);
                sb.append("🤖 **AI 분석 결과**\n");
                
                if (llmAnalysis.containsKey("summary")) {
                    String summary = llmAnalysis.getString("summary");
                    if (summary != null && !summary.trim().isEmpty()) {
                        sb.append("• 요약: ").append(summary.trim()).append("\n");
                    }
                }
                
                if (llmAnalysis.containsKey("riskLevel")) {
                    String riskLevel = llmAnalysis.getString("riskLevel");
                    sb.append("• 위험도: ").append(getRiskLevelEmoji(riskLevel)).append(" ").append(riskLevel).append("\n");
                }
                sb.append("\n");
            }
            
            // 분석 완료 시간
            if (document.containsKey("analysisTimestamp")) {
                sb.append("⏰ **분석 완료 시간**: ").append(document.getString("analysisTimestamp")).append("\n");
            }
            
            sb.append("\n💬 궁금한 점이 있으시면 언제든 질문해주세요!");
            
        } catch (Exception e) {
            logger.warn("Document 파싱 중 오류 발생, 기본 메시지로 대체: {}", e.getMessage());
            sb.setLength(0); // 기존 내용 클리어
            sb.append("📊 **파일 분석이 완료되었습니다.**\n\n");
            sb.append("상세 결과를 표시하는 중 일부 오류가 발생했지만, 분석은 성공적으로 완료되었습니다.\n");
            sb.append("궁금한 점이 있으시면 언제든 질문해주세요!");
        }
        
        return sb.toString();
    }
    
    /**
     * 파일 크기를 읽기 쉬운 형태로 포맷합니다.
     */
    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " bytes";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024));
        return String.format("%.1f GB", bytes / (1024.0 * 1024 * 1024));
    }
    
    /**
     * 위험도에 따른 이모지를 반환합니다.
     */
    private String getRiskLevelEmoji(String riskLevel) {
        if (riskLevel == null) return "❓";
        switch (riskLevel.toLowerCase()) {
            case "high": case "높음": return "🔴";
            case "medium": case "보통": return "🟡";
            case "low": case "낮음": return "🟢";
            default: return "❓";
        }
    }
}
