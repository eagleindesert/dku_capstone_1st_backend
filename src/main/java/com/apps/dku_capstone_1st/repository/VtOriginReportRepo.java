package com.apps.dku_capstone_1st.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import com.apps.dku_capstone_1st.model.vtoriginreport.VtoriginReport;

import java.util.List;
import java.util.Optional;

@Repository
public interface VtOriginReportRepo extends MongoRepository<VtoriginReport, String> {

    // ID로 검색
    Optional<VtoriginReport> findById(String id);
    /*
     * // SHA1으로 검색
     * Optional<ScanResult> findByDataAttributesSha1(String sha1);
     * 
     * // MD5로 검색
     * Optional<ScanResult> findByDataAttributesMd5(String md5);
     * 
     * // 특정 태그를 가진 결과 검색
     * List<ScanResult> findByDataAttributesTagsContaining(String tag);
     * 
     * // 특정 기간 내에 분석된 결과 검색
     * 
     * @Query("{'data.attributes.lastAnalysisDate': {$gte: ?0, $lte: ?1}}")
     * List<ScanResult> findByAnalysisDateBetween(Long startDate, Long endDate);
     * 
     * // 악성으로 판정된 결과만 검색 (malicious 수가 특정 임계값 이상)
     * 
     * @Query("{'data.attributes.lastAnalysisStats.malicious': {$gte: ?0}}")
     * List<ScanResult> findMaliciousResults(Integer minMaliciousCount);
     */
}