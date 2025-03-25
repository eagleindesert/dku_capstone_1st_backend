package com.apps.dku_capstone_1st.service;

import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class JsonService {

    @Autowired
    private MongoTemplate mongoTemplate;

    /**
     * 컬렉션의 모든 문서를 조회합니다.
     */
    public List<Document> findAllDocuments(String collectionName) {
        return mongoTemplate.findAll(Document.class, collectionName);
    }

    /**
     * ID로 특정 문서를 조회합니다.
     */
    public Optional<Document> findDocumentById(String collectionName, String id) {
        Document document = mongoTemplate.findById(id, Document.class, collectionName);
        return Optional.ofNullable(document);
    }

    /**
     * 필드 값으로 문서를 검색합니다.
     */
    public List<Document> findDocumentsByField(String collectionName, String fieldName, Object value) {
        Query query = new Query(Criteria.where(fieldName).is(value));
        return mongoTemplate.find(query, Document.class, collectionName);
    }

    /**
     * 페이지네이션을 적용하여 문서를 조회합니다.
     */
    public List<Document> findDocumentsWithPagination(
            String collectionName, int pageNumber, int pageSize) {
        Query query = new Query()
                .skip((long) pageNumber * pageSize)
                .limit(pageSize);
        return mongoTemplate.find(query, Document.class, collectionName);
    }
    
    /**
     * 컬렉션의 문서 수를 조회합니다.
     */
    public long countDocuments(String collectionName) {
        return mongoTemplate.count(new Query(), collectionName);
    }
}