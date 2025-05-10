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

    public String saveFileReportFromVT(String jsonString, String collectionName) {
        // String을 MongoDB Document로 변환
        Document document = Document.parse(jsonString);
        // 컬렉션에 저장
        Document savedDocument = mongoTemplate.save(document, collectionName); 

        return savedDocument.get("_id").toString(); // 저장된 문서의 ID를 반환
    }
}
