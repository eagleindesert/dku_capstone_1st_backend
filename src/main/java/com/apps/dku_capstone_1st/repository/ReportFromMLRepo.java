package com.apps.dku_capstone_1st.repository;

import org.springframework.stereotype.Repository;
import org.springframework.data.mongodb.repository.MongoRepository;
import com.apps.dku_capstone_1st.model.ReportFromML;

@Repository
public interface ReportFromMLRepo extends MongoRepository<ReportFromML, String> {
    
}
