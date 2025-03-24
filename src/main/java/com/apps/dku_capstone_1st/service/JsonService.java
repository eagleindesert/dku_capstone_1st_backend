package com.apps.dku_capstone_1st.service;

import com.apps.dku_capstone_1st.entity.VTApiReport;
import com.apps.dku_capstone_1st.repository.JsonRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class JsonService {
    
    private final JsonRepository jsonRepository;
    
    public JsonService(JsonRepository jsonRepository) {
        this.jsonRepository = jsonRepository;
    }
    
    // 모든 사용자 조회
    public List<VTApiReport> findAllUsers() {
        return jsonRepository.findAll();
    }
    
    // ID로 사용자 조회
    public Optional<VTApiReport> findUserById(String id) {
        return jsonRepository.findById(id);
    }
    
    // 이름으로 사용자 조회
    public List<VTApiReport> findUsersByName(String name) {
        return jsonRepository.findByName(name);
    }
    
    // 사용자 저장
    public VTApiReport saveUser(VTApiReport user) {
        return jsonRepository.save(user);
    }
    
    // 사용자 삭제
    public void deleteUser(String id) {
        jsonRepository.deleteById(id);
    }
}