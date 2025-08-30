package com.apps.dku_capstone_1st.controller;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sessions")
public class SessionApiController {

    @Autowired
    private SessionRegistry sessionRegistry;

    /**
     * 현재 등록된 모든 세션 정보 반환
     */
    @GetMapping("/active")
    public List<SessionInfo> getActiveSessions() {
        List<SessionInfo> sessionInfoList = new ArrayList<>();
        List<Object> allPrincipals = sessionRegistry.getAllPrincipals();
        
        for (Object principal : allPrincipals) {
            if (principal instanceof UserDetails) {
                UserDetails userDetails = (UserDetails) principal;
                List<SessionInformation> sessions = sessionRegistry.getAllSessions(principal, false);
                
                for (SessionInformation sessionInfo : sessions) {
                    SessionInfo info = new SessionInfo();
                    info.setUsername(userDetails.getUsername());
                    info.setSessionId(sessionInfo.getSessionId());
                    info.setLastRequest(sessionInfo.getLastRequest());
                    info.setExpired(sessionInfo.isExpired());
                    sessionInfoList.add(info);
                }
            }
        }
        
        return sessionInfoList;
    }

    /**
     * 세션 개수 정보
     */
    @GetMapping("/count")
    public SessionCount getSessionCount() {
        List<Object> allPrincipals = sessionRegistry.getAllPrincipals();
        int totalUsers = allPrincipals.size();
        int totalSessions = 0;
        
        for (Object principal : allPrincipals) {
            List<SessionInformation> sessions = sessionRegistry.getAllSessions(principal, false);
            totalSessions += sessions.size();
        }
        
        return new SessionCount(totalUsers, totalSessions);
    }

    /**
     * 세션 정보 DTO
     */
    public static class SessionInfo {
        private String username;
        private String sessionId;
        private Date lastRequest;
        private boolean expired;

        // Getters and Setters
        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getSessionId() {
            return sessionId;
        }

        public void setSessionId(String sessionId) {
            this.sessionId = sessionId;
        }

        public Date getLastRequest() {
            return lastRequest;
        }

        public void setLastRequest(Date lastRequest) {
            this.lastRequest = lastRequest;
        }

        public boolean isExpired() {
            return expired;
        }

        public void setExpired(boolean expired) {
            this.expired = expired;
        }

        // 세션 ID를 짧게 표시하는 헬퍼 메서드
        public String getShortSessionId() {
            return sessionId != null && sessionId.length() > 8 ? 
                sessionId.substring(0, 8) + "..." : sessionId;
        }
    }

    /**
     * 세션 개수 DTO
     */
    public static class SessionCount {
        private int totalUsers;
        private int totalSessions;

        public SessionCount(int totalUsers, int totalSessions) {
            this.totalUsers = totalUsers;
            this.totalSessions = totalSessions;
        }

        public int getTotalUsers() {
            return totalUsers;
        }

        public int getTotalSessions() {
            return totalSessions;
        }
    }
}