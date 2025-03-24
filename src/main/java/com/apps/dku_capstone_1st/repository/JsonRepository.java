package com.apps.dku_capstone_1st.repository;

import com.apps.dku_capstone_1st.entity.VTApiReport;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JsonRepository extends MongoRepository<VTApiReport, String> {
    
    // 이름으로 사용자 찾기
    List<VTApiReport> findByName(String name);
    
    // 이메일로 사용자 찾기
    VTApiReport findByEmail(String email);
    
    // 나이가 특정 값보다 큰 사용자 찾기
    List<VTApiReport> findByAgeGreaterThan(int age);
}