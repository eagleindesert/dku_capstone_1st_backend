package com.apps.dku_capstone_1st.repository;

import org.springframework.stereotype.Repository;

import com.apps.dku_capstone_1st.model.reportfromML.ReportFromML;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

@Repository
public interface ReportFromMLRepo extends MongoRepository<ReportFromML, String> {
    // ID로 검색
    Optional<ReportFromML> findBy_id(String id);

}
