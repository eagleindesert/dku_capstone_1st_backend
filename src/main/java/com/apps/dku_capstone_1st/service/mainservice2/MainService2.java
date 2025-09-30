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
import com.apps.dku_capstone_1st.model.ChatFromLLM;

// 채팅 기능을 위한 서비스
@Service
public class MainService2 {

    private static final Logger logger = LoggerFactory.getLogger(MainService2.class);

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

        // LLM에 질문을 전송하여 답변을 받음 (JSON 형식)
        String answerOfLLM = chatFromLLMService.chatWithLLM(pk_report_from_vt, questionOfUser);

        // JSON 문자열을 Document로 파싱하여 실제 답변 추출
        String actualAnswer;
        try {
            // JSON 문자열을 Document로 파싱
            org.bson.Document answerDoc = org.bson.Document.parse(answerOfLLM);

            // "answer" 필드에서 실제 답변 문자열 추출
            actualAnswer = answerDoc.getString("answer");

            if (actualAnswer == null || actualAnswer.trim().isEmpty()) {
                logger.warn("LLM 응답에서 answer 필드가 비어있음 - 세션: {}, 원본 JSON: {}", sessionId, answerOfLLM);
                actualAnswer = "죄송합니다. 답변을 생성하는 중 문제가 발생했습니다.";
            }

            logger.debug("LLM JSON 응답 파싱 완료 - 세션: {}, 실제 답변: {}", sessionId, actualAnswer);

        } catch (Exception e) {
            logger.error("LLM JSON 응답 파싱 실패 - 세션: {}, 원본 JSON: {}, 오류: {}",
                    sessionId, answerOfLLM, e.getMessage());

            // 파싱 실패 시 원본 문자열을 그대로 사용 (fallback)
            actualAnswer = answerOfLLM;
        }

        // 추출된 실제 답변을 ChatFromLLM 형식으로 매핑
        try {
            // ChatFromLLM 객체 생성
            ChatFromLLM chatFromLLM = new ChatFromLLM();
            chatFromLLM.setMessage(actualAnswer); // 실제 답변 문자열 저장

            // MongoDB에 저장 (자동으로 _id 생성됨)
            ChatFromLLM savedChatFromLLM = mongoTemplate.save(chatFromLLM, "chatfromLLM");

            // 저장된 문서의 _id를 세션과 연결하여 저장 (추후 참조용)
            String llmResponseId = savedChatFromLLM.get_id();

            logger.info("LLM 답변이 ChatFromLLM 컬렉션에 저장됨 - ID: {}, 세션: {}", llmResponseId, sessionId);

        } catch (Exception e) {
            logger.error("ChatFromLLM 저장 중 오류 발생 - 세션: {}, 오류: {}", sessionId, e.getMessage(), e);
            // 저장 실패해도 답변은 반환 (비즈니스 로직 연속성 보장)
        }

        // LLM의 실제 답변을 DB에 저장
        chatManageService.addMessage(sessionId, "llm", actualAnswer, "answer_of_llm");

        return actualAnswer; // 실제 답변 문자열 반환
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
            logger.error("PK_ReportFromVT 조회 실패 - sessionId: {}, 오류: {}", sessionId, e.getMessage());
            return null;
        }
    }
}