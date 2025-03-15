package com.apps.dku_capstone_1st.service;

import com.apps.dku_capstone_1st.entity.Data;
import com.apps.dku_capstone_1st.repository.DataRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DataService {
    
    private final DataRepository userRepository;
    
    public DataService(DataRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    public List<Data> getAllUsers() {
        return userRepository.findAll();
    }
    
    public Data saveUser(Data user) {
        return userRepository.save(user);
    }
    
    public Optional<Data> getUserById(Long id) {
        return userRepository.findById(id);
    }
    
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}