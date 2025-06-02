package com.apps.dku_capstone_1st.service.mainservice1.workflow;

/**
 * 분석 과정에서 발생하는 예외
 */
public class AnalysisException extends Exception {
    
    private final String stepName;
    
    public AnalysisException(String stepName, String message) {
        super(String.format("[%s] %s", stepName, message));
        this.stepName = stepName;
    }
    
    public AnalysisException(String stepName, String message, Throwable cause) {
        super(String.format("[%s] %s", stepName, message), cause);
        this.stepName = stepName;
    }
    
    public String getStepName() {
        return stepName;
    }
}
