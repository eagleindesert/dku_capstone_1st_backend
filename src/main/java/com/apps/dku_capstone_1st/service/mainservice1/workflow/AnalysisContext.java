package com.apps.dku_capstone_1st.service.mainservice1.workflow;

import java.util.HashMap;
import java.util.Map;

/**
 * 분석 과정에서 공유되는 컨텍스트 정보
 */
public class AnalysisContext {
    private final Map<String, Object> data = new HashMap<>();
    
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> type) {
        Object value = data.get(key);
        if (value == null) {
            return null;
        }
        
        if (type.isInstance(value)) {
            return (T) value;
        }
        
        throw new IllegalArgumentException(
            String.format("Value for key '%s' is not of type %s", key, type.getSimpleName())
        );
    }
    
    public void put(String key, Object value) {
        data.put(key, value);
    }
    
    public boolean containsKey(String key) {
        return data.containsKey(key);
    }
    
    public void remove(String key) {
        data.remove(key);
    }
    
    public void clear() {
        data.clear();
    }
    
    // 자주 사용되는 키들을 상수로 정의
    public static class Keys {
        public static final String FILE_NAME = "fileName";
        public static final String FILE_HASH = "fileHash";
        public static final String IS_APK = "isApk";
        public static final String VT_RAW_REPORT = "vtRawReport";
        public static final String VT_FE_REPORT = "vtFeReport";
        public static final String VT_LLM_REPORT = "vtLlmReport";
        public static final String LLM_RAW_REPORT = "llmRawReport";
        public static final String LLM_REPORT = "llmReport";
    }
}
