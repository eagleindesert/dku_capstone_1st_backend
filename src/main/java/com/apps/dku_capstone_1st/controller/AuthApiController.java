package com.apps.dku_capstone_1st.controller;

import com.apps.dku_capstone_1st.model.User;
import com.apps.dku_capstone_1st.service.loginservice.LoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.Map;

/**
 * React 등 SPA 프론트엔드와 통신하는 REST API 컨트롤러
 */
@RestController
@RequestMapping("/api")
public class AuthApiController {
    @Autowired
    private LoginService userService;

    /**
     * 로그인 API (POST /api/login)
     * @param req { username, password }
     * @return 로그인 성공/실패 JSON
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> req, HttpSession session) {
        String username = req.get("username");
        String password = req.get("password");
        User user = userService.authenticate(username, password);
        if (user != null) {
            session.setAttribute("user", user);
            return ResponseEntity.ok(Map.of("result", "success", "username", user.getUsername()));
        } else {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
        }
    }

    /**
     * 로그아웃 API (POST /api/logout)
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("result", "logout"));
    }

    /**
     * 현재 로그인된 사용자 정보 (GET /api/me)
     */
    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
        }
    }
}
