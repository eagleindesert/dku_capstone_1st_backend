package com.apps.dku_capstone_1st.repository;

import com.apps.dku_capstone_1st.entity.Data;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DataRepository extends JpaRepository<Data, Long> {
    
}