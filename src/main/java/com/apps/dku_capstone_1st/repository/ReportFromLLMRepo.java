package com.apps.dku_capstone_1st.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import org.springframework.stereotype.Repository;

import com.apps.dku_capstone_1st.model.ReportFromLLM;
import com.apps.dku_capstone_1st.model.reportfromML.ReportFromML;

@Repository
public interface ReportFromLLMRepo extends MongoRepository<ReportFromLLM, String> {

    Optional<ReportFromML> findBy_id(String id);

    // 기존 attributes의 값을 수정 혹은 새 attribute와 그 값을 추가하는 메소드
    // .lionic. 에서 lionic를 매개변수화 시켜서 사용할 수 있도록 함.
    @Query(value = "{'_id': ?0}")
    @Update("{ '$set': { 'data.attributes.lastAnalysisResults.lionic.?1': ?2 } }")
    void addAttributeField(String id, String fieldName, String fieldValue);
}
