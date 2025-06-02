package com.apps.dku_capstone_1st.service.mainservice1.workflow;

/**
 * 분석 워크플로우의 각 단계를 나타내는 인터페이스
 */
public interface AnalysisStep<T, R> {
    
    /**
     * 분석 단계를 실행합니다.
     * 
     * @param input 입력 데이터
     * @param context 분석 컨텍스트
     * @return 처리 결과
     * @throws AnalysisException 분석 중 오류 발생 시
     */
    R execute(T input, AnalysisContext context) throws AnalysisException;
    
    /**
     * 이 단계의 이름을 반환합니다.
     * 
     * @return 단계 이름
     */
    String getStepName();
}
