package com.apps.dku_capstone_1st.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.apps.dku_capstone_1st.model.Data;

@Repository
public interface DataRepository extends JpaRepository<Data, Long> {
    
}