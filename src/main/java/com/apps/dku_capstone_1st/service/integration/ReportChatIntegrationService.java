package com.apps.dku_capstone_1st.service.integration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.apps.dku_capstone_1st.service.mainservice2.ChatManageService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.bson.Document;

/**
 * MainService1(파일 분석)과 MainService2(채팅) 간의 통합을 담당하는 서비스
 * MongoDB 기반 세션 관리를 통해 분석 결과를 채팅 로그에 저장 (간소화된 버전)
 * 
 * 주요 기능:
 * - 핵심 분석 결과만 간단하게 저장
 * - 불필요한 JSON 데이터 최소화
 * - 사용자 친화적인 요약 정보 제공
 */
@Service
public class ReportChatIntegrationService {

    private static final Logger logger = LoggerFactory.getLogger(ReportChatIntegrationService.class);

    @Autowired
    private ChatManageService chatManageService;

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
     * FileAnalysisWorkflow에서 호출하는 기존 메서드와의 호환성을 위한 메서드
     * REST API 응답 형태 그대로 DB에 저장
     * 
     * @param finalReport MongoDB Document 형태의 최종 분석 보고서
     * @param sessionId   세션 ID
     * @return reportToFE 최종적으로 FE로 리턴될 보고서
     */
    public Document saveReportToChat(org.bson.Document finalReport, String sessionId, String fileName) {
        try {
            if (finalReport == null) {
                logger.warn("분석 결과가 null입니다. 세션: {}", sessionId);
                return null;
            }

            // fileName을 매개변수로 받음
            if (fileName == null) {
                fileName = "unknown_file";
            }

            /*
             * 세션 생성 또는 가져오기, 현재 필요 없음. 후에 필요하면 추가
             * 내 생각엔, 한 채팅 세션에 두개 이상의 파일을 올리는 기능을 추가할 경우에
             * 이 기능이 필요할 것으로 보임
             */
            /* chatManageService.createOrGetSession(sessionId, fileName); */

            // REST API 응답 형태 그대로 생성
            String restApiResponse = createRestApiResponse(sessionId, finalReport, fileName);

            // REST API 응답 형태 그대로 DB에 저장
            chatManageService.addMessage(sessionId, "system", restApiResponse, "analysis_result");

            // 파일 해시가 있으면 분석 완료 표시
            String fileHash = finalReport.getString("fileHash");
            if (fileHash != null) {
                chatManageService.markAnalysisCompleted(sessionId, fileHash);
            }

            logger.info("FE로 가는 REST API 응답 형태가 만들어지고 동시에 채팅 세션에 저장됨 - 세션: {}, 파일: {}", sessionId, fileName);
            Document reportToFE = Document.parse(restApiResponse);
            return reportToFE;

        } catch (Exception e) {
            logger.error("REST API 응답 저장 중 오류 발생 - 세션: {}, 오류: {}",
                    sessionId, e.getMessage(), e);

            // 기본 메시지라도 저장
            try {
                chatManageService.addMessage(sessionId, "system",
                        "파일 분석이 완료되었지만 결과 저장 중 오류가 발생했습니다.", "error");
            } catch (Exception chatError) {
                logger.error("기본 메시지 저장도 실패: {}", chatError.getMessage());
            }

            return null;
        }
    }

    /**
     * REST API 응답 형태 그대로 생성
     * {
     * "sessionId": <세션 Id>,
     * "fileName" : <파일 이름>
     * "analysisResult": { finalReport Document }
     * }
     */
    private String createRestApiResponse(String sessionId, org.bson.Document finalReport, String fileName) {
        // JSON 형태로 변환
        org.bson.Document responseDoc = new org.bson.Document();
        responseDoc.append("sessionId", sessionId);
        responseDoc.append("fileName", fileName);
        responseDoc.append("analysisResult", finalReport);

        return responseDoc.toJson();
    }
}