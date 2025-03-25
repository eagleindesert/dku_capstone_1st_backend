package com.apps.dku_capstone_1st.controller;

import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.apps.dku_capstone_1st.service.JsonService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/json")
public class JsonController {

    @Autowired
    private JsonService documentService;

    /**
     * 컬렉션의 모든 문서를 조회합니다.
     */
    @GetMapping("/{collectionName}")
    public ResponseEntity<List<Document>> getAllDocuments(
            @PathVariable("collectionName") String collectionName) {
        return ResponseEntity.ok(documentService.findAllDocuments(collectionName));
    }

    /**
     * ID로 특정 문서를 조회합니다.
     */
    @GetMapping("/{collectionName}/{id}")
    public ResponseEntity<?> getDocumentById(
            @PathVariable("collectionName") String collectionName,
            @PathVariable("id") String id) {
        return documentService.findDocumentById(collectionName, id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 필드 값으로 문서를 검색합니다.
     */
    @GetMapping("/{collectionName}/search")
    public ResponseEntity<List<Document>> searchDocuments(
            @PathVariable("collectionName") String collectionName,
            @RequestParam("field") String field,
            @RequestParam("value") String value) {
        return ResponseEntity.ok(
                documentService.findDocumentsByField(collectionName, field, value));
    }

    /**
     * 페이지네이션을 적용하여 문서를 조회합니다.
     */
    @GetMapping("/{collectionName}/page")
    public ResponseEntity<Map<String, Object>> getDocumentsWithPagination(
            @PathVariable("collectionName") String collectionName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        List<Document> documents = documentService.findDocumentsWithPagination(
                collectionName, page, size);
        long totalItems = documentService.countDocuments(collectionName);
        long totalPages = (long) Math.ceil((double) totalItems / size);
        
        Map<String, Object> response = new HashMap<>();
        response.put("documents", documents);
        response.put("currentPage", page);
        response.put("totalItems", totalItems);
        response.put("totalPages", totalPages);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 에러 처리를 위한 예외 핸들러
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleExceptions(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("오류 발생: " + ex.getMessage());
    }
}