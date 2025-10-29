package com.apps.dku_capstone_1st.config.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

import com.apps.dku_capstone_1st.service.loginservice.CustomUserDetailsService;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    // Redis 세션 사용 시 Spring Session이 자동으로 SessionRegistry를 관리합니다.
    // 하지만 API에서 세션 정보를 조회하기 위해 유지합니다.
    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    // Redis 세션 사용 시에도 SecurityContextRepository는 유지합니다.
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(customUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/debug1/**").permitAll() // 디버그 컨트롤러 !!!
                        .requestMatchers("/h2-console/**").permitAll() // H2 데이터베이스 콘솔
                        .requestMatchers("/api/auth/register", "/api/auth/login", "/api/auth/logout").permitAll()
                        .requestMatchers("/api/auth/status").permitAll() // 인증 상태 확인용
                        .requestMatchers("/api/upload/**").permitAll() // 파일 업로드 - /** 패턴 추가
                        .requestMatchers("/api/chat", "/api/chat/**").permitAll() // 채팅 기능
                        .requestMatchers("/api/analysis/**").permitAll() // 분석 상태 확인
                        .requestMatchers("/api/redis/**").permitAll() // Redis 세션 테스트용 (개발 단계에서만)
                        .requestMatchers("/api/auth/me", "/api/sessions/**").authenticated() // 인증 필요한 API
                        .requestMatchers("/api/chats-of-user/**").authenticated() // 사용자 채팅 세션 관리 (인증 필요)
                        .anyRequest().authenticated())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                        .maximumSessions(10) // 최대 세션 수 증가
                        .maxSessionsPreventsLogin(false)
                        .sessionRegistry(sessionRegistry()))
                .securityContext(context -> context
                        .securityContextRepository(securityContextRepository()))
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/h2-console/**", "/api/**", "/upload", "/debug1/**"))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, authException) -> {
                            // REST API 전용: 모든 인증 오류에 대해 JSON 응답 반환
                            response.setStatus(401);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"result\":\"error\",\"message\":\"인증이 필요합니다.\"}");
                        }))
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin()) // H2 콘솔을 위해
                )
                .authenticationProvider(authenticationProvider());

        return http.build();
    }
}