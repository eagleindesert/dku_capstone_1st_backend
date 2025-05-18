package com.apps.dku_capstone_1st.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.apps.dku_capstone_1st.model.reportfromVT.reportfromVTtoLLM.ReportFromVTToLLM;

@Repository
public interface ReportFromVTToLLMRepo extends MongoRepository<ReportFromVTToLLM, String> {
    // ID로 검색
       // Optional<ReportFromVTToLLM> findBy_id(String id);
}
