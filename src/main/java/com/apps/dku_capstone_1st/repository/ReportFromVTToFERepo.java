package com.apps.dku_capstone_1st.repository;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import org.springframework.stereotype.Repository;

import com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoFE.ReportFromVTToFE;

import java.util.Optional;

@Repository
public interface ReportFromVTToFERepo extends MongoRepository<ReportFromVTToFE, String> {

        // ID로 검색
        Optional<ReportFromVTToFE> findBy_id(String id);

        // 기존 attributes의 값을 수정 혹은 새 attribute와 그 값을 추가하는 메소드
        // .lionic. 에서 lionic를 매개변수화 시켜서 사용할 수 있도록 함.
        @Query(value = "{'_id': ?0}")
        @Update("{ '$set': { 'data.attributes.lastAnalysisResults.lionic.?1': ?2 } }")
        void addAttributeField(String id, String fieldName, String fieldValue);

        /**
         * ID로 문서를 검색하되, data.attributes.lastAnalysisResults 내의 각 엔진(AnalysisResult 타입의
         * 필드)에 대해
         * result 필드가 null인 경우 해당 엔진 필드의 값을 null로 설정하여 반환합니다.
         *
         * 중요: 아래 파이프라인의 'Lionic', 'Bkav' 등은 EnginesList 클래스 내부에 실제 정의된
         * 필드명으로 교체해야 합니다. 또한, EnginesList 클래스에 포함된 모든 필드를 명시적으로
         * 이 쿼리 내에서 처리해야 합니다. 여기에 명시되지 않은 EnginesList의 필드는
         * 결과 객체의 lastAnalysisResults에서 누락될 수 있습니다.
         *
         * @param id 검색할 문서의 ID
         * @return 조건에 따라 필터링된 ReportFromVTtoFE 객체를 포함하는 Optional
         */
        /*
        @Aggregation(pipeline = {
                        "{ $match: { '_id': ?0 } }",
                        "{ $addFields: { " +
                                        "'data.attributes.lastAnalysisResults': { " +
                                        // --- EnginesList 클래스의 각 AnalysisResult 타입 필드에 대해 아래 패턴을 반복 ---
                                        // 예시: EnginesList 클래스에 'Lionic' 필드가 AnalysisResult 타입으로 존재한다고 가정
                                        "  'Lionic': { $cond: { if: { $eq: ['$data.attributes.lastAnalysisResults.Lionic.result', null] }, then: null, else: '$data.attributes.lastAnalysisResults.Lionic' } }, "
                                        +
                                        // 예시: EnginesList 클래스에 'Bkav' 필드가 AnalysisResult 타입으로 존재한다고 가정
                                        "  'Bkav': { $cond: { if: { $eq: ['$data.attributes.lastAnalysisResults.Bkav.result', null] }, then: null, else: '$data.attributes.lastAnalysisResults.Bkav' } } "
                                        +
                                        // 여기에 EnginesList 클래스에 있는 다른 모든 필드들을 추가해야 합니다.
                                        // 만약 EnginesList에 'Lionic', 'Bkav' 외의 다른 필드(예: 'McAfee', 'OtherEngine', 또는
                                        // AnalysisResult가 아닌 타입의 필드)가 있다면,
                                        // 해당 필드들도 여기에 명시적으로 포함시켜야 합니다.
                                        // AnalysisResult 타입이 아닌 필드는 원래 값을 그대로 유지하도록 설정합니다.
                                        // 예: " 'someOtherFieldInEnginesList':
                                        // '$data.attributes.lastAnalysisResults.someOtherFieldInEnginesList' "
                                        // --- 반복 끝 ---
                                        "} " +
                                        "}}"
        })
        Optional<ReportFromVTToFE> findByIdAndFilterNullEngineResults(String id); //현재 개발 중
        */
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