package com.apps.dku_capstone_1st.repository;

import org.springframework.stereotype.Repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import com.apps.dku_capstone_1st.model.ReportFromML;
import com.apps.dku_capstone_1st.model.reportfromVT.ReportFromVT;

@Repository
public interface ReportFromMLRepo extends MongoRepository<ReportFromML, String> {
    // ID로 검색
    Optional<ReportFromML> findBy_id(String id);

}
