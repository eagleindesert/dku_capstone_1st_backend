package com.apps.dku_capstone_1st.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.security.web.context.SecurityContextRepository;

import com.apps.dku_capstone_1st.model.User;
import com.apps.dku_capstone_1st.service.loginservice.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * REST API 기반 인증 컨트롤러
 * JSON 요청/응답으로 로그인, 회원가입, 사용자 정보 조회 등을 처리
 */
@RestController
@RequestMapping(value = "/api/auth", produces = "application/json")
public class AuthRestController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserService userService;

    // SecurityContext를 세션에 저장하기 위한 Repository (Bean으로 주입받는 것이 더 좋음)
    @Autowired
    private SecurityContextRepository securityContextRepository;

    /**
     * REST API 로그인
     * POST /api/auth/login
     * Content-Type: application/json
     * Body: {"username": "admin", "password": "1234"}
     */
    @PostMapping(value = "/login", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> login(@RequestBody LoginRequest request, HttpSession session,
            HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        try {
            // Spring Security의 AuthenticationManager 사용
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()));

            // 인증 성공시 SecurityContext에 저장
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // SecurityContext를 세션에 저장 (중요!)
            securityContextRepository.saveContext(SecurityContextHolder.getContext(), httpRequest, httpResponse);

            // 사용자 정보 추출
            User user = (User) authentication.getPrincipal();

            Map<String, Object> response = new HashMap<>();
            response.put("result", "success");
            response.put("message", "로그인 성공");
            response.put("user", Map.of(
                    "id", user.getId(),
                    "username", user.getUsername(),
                    "name", user.getName(),
                    "email", user.getEmail(),
                    "role", user.getRole(),
                    "level", user.getLevel()));

            // 헷갈릴 가능성 있어 제외
            // response.put("sessionId", session.getId());

            return ResponseEntity.ok(response);

        } catch (AuthenticationException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("result", "error");
            errorResponse.put("message", "로그인 실패: " + e.getMessage());

            return ResponseEntity.status(401).body(errorResponse);
        }
    }

    /**
     * REST API 로그아웃
     * POST /api/auth/logout
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        try {
            // 세션 무효화
            session.invalidate();

            // SecurityContext 정리
            SecurityContextHolder.clearContext();

            Map<String, Object> response = new HashMap<>();
            response.put("result", "success");
            response.put("message", "로그아웃 성공");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("result", "error");
            errorResponse.put("message", "로그아웃 실패: " + e.getMessage());

            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * 회원가입 API
     * POST /api/auth/register
     */
    @PostMapping(value = "/register", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            // 입력값 검증
            if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "사용자명은 필수입니다."));
            }
            if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "비밀번호는 필수입니다."));
            }
            if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "이메일은 필수입니다."));
            }
            if (request.getName() == null || request.getName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "이름은 필수입니다."));
            }

            // 사용자 등록
            User user = userService.registerUser(
                    request.getUsername(),
                    request.getPassword(),
                    request.getEmail(),
                    request.getName());

            Map<String, Object> response = new HashMap<>();
            response.put("result", "success");
            response.put("message", "회원가입이 완료되었습니다.");
            response.put("user", Map.of(
                    "id", user.getId(),
                    "username", user.getUsername(),
                    "name", user.getName(),
                    "email", user.getEmail(),
                    "role", user.getRole()));

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "서버 오류가 발생했습니다."));
        }
    }

    /**
     * 현재 로그인된 사용자 정보 조회
     * GET /api/auth/me
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {
            return ResponseEntity.status(401).body(Map.of("error", "로그인이 필요합니다."));
        }

        User user = (User) authentication.getPrincipal();

        Map<String, Object> response = new HashMap<>();
        response.put("result", "success");
        response.put("user", Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "name", user.getName(),
                "email", user.getEmail(),
                "role", user.getRole(),
                "level", user.getLevel()));

        return ResponseEntity.ok(response);
    }

    /**
     * 로그인 상태 확인
     * GET /api/auth/status
     */
    @GetMapping("/status")
    public ResponseEntity<?> getAuthStatus() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        Map<String, Object> response = new HashMap<>();

        if (authentication != null && authentication.isAuthenticated() &&
                !"anonymousUser".equals(authentication.getPrincipal())) {
            User user = (User) authentication.getPrincipal();
            response.put("authenticated", true);
            response.put("username", user.getUsername());
            response.put("role", user.getRole());
        } else {
            response.put("authenticated", false);
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/setlevel")
    public ResponseEntity<?> setLevel(@RequestParam String level,
            HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {
            return ResponseEntity.status(401).body(Map.of("error", "로그인이 필요합니다."));
        }

        User user = (User) authentication.getPrincipal();

        // level 유효성 검사
        if (level == null || level.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "level은 필수입니다."));
        }

        // level 값 검증 (허용된 값만 가능)
        String normalizedLevel = level.trim().toLowerCase();
        if (!normalizedLevel.equals("novice") &&
                !normalizedLevel.equals("intermediate") &&
                !normalizedLevel.equals("expert") &&
                !normalizedLevel.equals("auto")) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "유효하지 않은 level입니다. (허용값: novice, intermediate, expert, auto)"));
        }

        // Service 레이어를 통해 DB에 영속 저장
        User updatedUser = userService.setUserLevel(user, normalizedLevel);
        
        // 업데이트된 Authentication 객체를 SecurityContext에 저장
        Authentication updatedAuth = new UsernamePasswordAuthenticationToken(
            updatedUser,  // 세션의 user 객체 사용
            authentication.getCredentials(), 
            updatedUser.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(updatedAuth);
        
        // SecurityContext를 명시적으로 Redis에 저장
        securityContextRepository.saveContext(SecurityContextHolder.getContext(), httpRequest, httpResponse);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "사용자 레벨이 업데이트되었습니다.");
        response.put("level", updatedUser.getLevel());

        return ResponseEntity.ok(response);
    }

    /**
     * 로그인 요청 DTO
     */
    public static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    /**
     * 회원가입 요청 DTO
     */
    public static class RegisterRequest {
        private String username;
        private String password;
        private String email;
        private String name;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
