package com.apps.dku_capstone_1st.service.loginservice;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.apps.dku_capstone_1st.model.User;

@Service
public class LoginService {
    // 임시 사용자 데이터 저장소 (실제로는 데이터베이스 사용)
    private Map<String, User> users = new HashMap<>();
    
    public LoginService() {
        // 테스트용 사용자 데이터 초기화
        users.put("admin", new User("admin", "1234", "admin@example.com", "관리자"));
        users.put("user1", new User("user1", "password", "user1@example.com", "사용자1"));
        users.put("test", new User("test", "test123", "test@example.com", "테스트유저"));
    }
    
    /**
     * 사용자 인증 메서드
     * @param username 사용자 ID
     * @param password 비밀번호
     * @return 인증 성공 시 User 객체, 실패 시 null
     */
    public User authenticate(String username, String password) {
        User user = users.get(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }
    
    /**
     * 사용자명으로 사용자 정보 조회
     * @param username 사용자 ID
     * @return User 객체 또는 null
     */
    public User findByUsername(String username) {
        return users.get(username);
    }
    
    /**
     * 새 사용자 등록
     * @param user 등록할 사용자 정보
     * @return 등록 성공 여부
     */
    public boolean registerUser(User user) {
        if (users.containsKey(user.getUsername())) {
            return false; // 이미 존재하는 사용자
        }
        users.put(user.getUsername(), user);
        return true;
    }
    
    /**
     * 등록된 모든 사용자 목록 반환 (관리자용)
     * @return 사용자 Map
     */
    public Map<String, User> getAllUsers() {
        return new HashMap<>(users);
    }

}
