package com.apps.dku_capstone_1st.service;

import org.bson.Document;
import org.springframework.stereotype.Service;
import org.springframework.data.mongodb.core.MongoTemplate;

@Service
public class ReportSaveService {
    private MongoTemplate mongoTemplate;

    public ReportSaveService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public String saveFileReport(String jsonString, String collectionName) {
        // String을 MongoDB Document로 변환
        Document document = Document.parse(jsonString);
        Document savedDocument;
        // 컬렉션에 저장
        if (collectionName.equals("vtapireports")) {
            savedDocument = mongoTemplate.save(document, "vtapireports");
        } else if (collectionName.equals("reportfromML")) {
            savedDocument = mongoTemplate.save(document, "reportfromML");
        } else if(collectionName.equals("reportfromLLM")) {
            savedDocument = mongoTemplate.save(document, "reportfromLLM");
        } else if(collectionName.equals("chatlogwithLLM")) {
            savedDocument = mongoTemplate.save(document, "chatlogwithLLM");
        }
        else {
            savedDocument = null;
        }

        return savedDocument.get("_id").toString(); // 저장된 문서의 ID를 반환
    }
}
