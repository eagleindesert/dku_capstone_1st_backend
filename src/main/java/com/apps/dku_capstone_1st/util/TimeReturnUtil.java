package com.apps.dku_capstone_1st.util;

import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class TimeReturnUtil {
    // 날짜와 시간 형식 지정 (상수로 선언하여 재사용)
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 현재 날짜와 시간을 "yyyy-MM-dd HH:mm:ss" 형식의 문자열로 반환합니다.
     * 
     * @return 형식화된 현재 날짜 및 시간 문자열
     */
    public String getCurrentFormattedDateTime() {
        // 현재 날짜와 시간 가져오기
        LocalDateTime currentDateTime = LocalDateTime.now();
        // 형식에 맞춰 출력
        return currentDateTime.format(FORMATTER);
    }
}
