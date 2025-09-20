package com.apps.dku_capstone_1st.service.mainservice2;

import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.data.mongodb.core.MongoTemplate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.apps.dku_capstone_1st.repository.ChatLogWithLLMRepo;
import com.apps.dku_capstone_1st.service.ReportSaveService;
import com.apps.dku_capstone_1st.util.TimeReturnUtil;
import com.apps.dku_capstone_1st.repository.ReportFromVTToLLMRepo;

// 채팅 기능을 위한 서비스
@Service
public class MainService2 {

    private static final Logger logger = LoggerFactory.getLogger(ChatManageService.class);

    private ChatFromLLMService chatFromLLMService;
    private ChatManageService chatManageService;
    private ReportSaveService reportSaveService;
    private ChatLogWithLLMRepo chatLogWithLLMRepo;
    private TimeReturnUtil timeReturnUtil;
    private MongoTemplate mongoTemplate;
    private ReportFromVTToLLMRepo reportFromVTToLLMRepo;

    public MainService2(ChatFromLLMService chatFromLLMService, ChatManageService chatManageService,
            ReportSaveService reportSaveService, ChatLogWithLLMRepo chatLogWithLLMRepo,
            TimeReturnUtil timeReturnUtil, MongoTemplate mongoTemplate, ReportFromVTToLLMRepo reportFromVTToLLMRepo) {
        this.timeReturnUtil = timeReturnUtil;
        this.chatLogWithLLMRepo = chatLogWithLLMRepo;
        this.reportSaveService = reportSaveService;
        this.chatManageService = chatManageService;
        this.chatFromLLMService = chatFromLLMService;
        this.mongoTemplate = mongoTemplate;
        this.reportFromVTToLLMRepo = reportFromVTToLLMRepo;
    }

    public String mainService2Logic(String sessionId, String questionOfUser) {

        // 사용자의 질문을 DB에 저장
        chatManageService.addMessage(sessionId, "user", questionOfUser, "question_of_user");

        // sessionId에 해당하는 문서의 pk_report_from_vt를 받음
        String pk_report_from_vt = getPKReportFromVTBySessionId(sessionId);

        // 디버깅
        logger.info("테스트 - pk_report_from_vt: {}", pk_report_from_vt);

        // LLM에 질문을 전송하여 답변을 받음
        // 왜 에러가 여기서 발생 하..
        String answerOfLLM = chatFromLLMService.chatWithLLM(pk_report_from_vt, questionOfUser);

        // 디버깅
        // String answerOfLLM = "abc";

        // LLM의 답변을 DB에 저장
        chatManageService.addMessage(sessionId, "llm", answerOfLLM, "answer_of_llm");

        return answerOfLLM;
    }

    /**
     * sessionId(PK)로 해당 세션의 PK_ReportFromVT을 조회하는 메서드
     * 
     * @param sessionId 세션 ID (_id 역할)
     * @return PK_ReportFromVT 또는 null (세션이 없거나 PK_ReportFromVT이 없는 경우)
     */
    public String getPKReportFromVTBySessionId(String sessionId) {
        try {
            // ChatManageService를 통해 세션 조회
            // sessionId가 _id이므로 O(1) 조회 가능
            return chatManageService.getPKReportFromVTBySessionId(sessionId);
        } catch (Exception e) {
            // 로그 출력 후 null 반환
            System.err.println("PK_ReportFromVT 조회 실패 - sessionId: " + sessionId + ", 오류: " + e.getMessage());
            return null;
        }
    }
}
