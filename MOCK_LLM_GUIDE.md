## 🚀 LLM API 디버깅용 Mock 데이터 활용 방법

### 📁 생성된 파일들
1. **Mock JSON 데이터**
   - `src/main/resources/mock-data/sample-llm-analysis-response.json`
   - `src/main/resources/mock-data/sample-llm-chat-response.json`

2. **개발용 프로파일 설정**  
   - `src/main/resources/application-development.properties`

3. **Mock 서비스**
   - `src/main/java/.../service/mock/MockLLMService.java`

### 🔧 적용 방법

#### 방법 1: 프로파일 기반 자동 적용 (권장)

**1단계: 기존 서비스에 조건부 로직 추가**

`ReportFromLLMService.java`에 다음 코드를 추가:

```java
@Value("${debug.use-mock-llm:false}")
private boolean useMockLLM;

@Autowired(required = false)
private MockLLMService mockLLMService;

// 기존 메서드를 다음과 같이 수정
public String getReportFromLLM(String fileName, ReportFromVTToLLM reportFromVTToLLM) {
    if (useMockLLM && mockLLMService != null) {
        return mockLLMService.getMockAnalysisResponse(fileName, reportFromVTToLLM);
    }
    
    // 기존 실제 API 호출 코드
    String url = "http://flask-app:5000/analyze";
    // ... 나머지 기존 코드
}
```

**2단계: 개발 모드로 실행**

```bash
# IDE에서 Active profiles를 'development'로 설정하거나
java -jar app.jar --spring.profiles.active=development

# 또는 환경변수로
export SPRING_PROFILES_ACTIVE=development
```

#### 방법 2: 환경변수로 즉시 적용

**현재 프로젝트에 바로 적용하려면:**

`application.properties`에 한 줄만 추가:
```properties
debug.use-mock-llm=true
```

### 📊 Mock 데이터 커스터마이징

#### 분석 결과 Mock 데이터 수정
`sample-llm-analysis-response.json`을 편집하여 다양한 시나리오 테스트:

```json
{
  "analysis_result": "clean",     // "clean", "malicious", "suspicious"
  "confidence_score": 0.95,      // 0.0 ~ 1.0
  "threat_level": "low",          // "low", "medium", "high", "critical"
  "malware_type": null,           // null 또는 "trojan", "virus", "adware" 등
}
```

#### 채팅 응답 Mock 데이터 수정
`sample-llm-chat-response.json`:

```json
{
  "response": "사용자 질문에 대한 맞춤형 답변",
  "follow_up_questions": ["추가 질문 1", "추가 질문 2"],
  "confidence": 0.92
}
```

### 🎯 장점

✅ **기존 코드 무손상**: 기존 로직을 전혀 건들지 않음
✅ **즉시 적용 가능**: 설정 한 줄로 Mock 모드 활성화  
✅ **실제 API 비용 절약**: 개발/디버깅 시 외부 API 호출 없음
✅ **다양한 시나리오 테스트**: JSON 파일 수정으로 다양한 응답 테스트
✅ **성능 향상**: 네트워크 호출 없이 즉시 응답
✅ **오프라인 개발**: 인터넷 연결 없이도 개발 가능

### 🚦 사용 시나리오

1. **개발 단계**: `debug.use-mock-llm=true`로 설정하여 빠른 개발
2. **테스트 단계**: 다양한 Mock 응답으로 예외 상황 테스트  
3. **운영 단계**: `debug.use-mock-llm=false`로 실제 API 사용

### ⚠️ 주의사항

- 운영 환경에서는 반드시 `debug.use-mock-llm=false`로 설정
- Mock 데이터는 실제 LLM API 응답 형식과 동일하게 작성
- 로그를 확인하여 Mock 모드 동작 여부 확인: `🔧 [DEBUG MODE]` 메시지 확인

### 📝 추가 개선 사항

필요시 다음 기능들도 추가 가능:
- 다양한 Mock 응답 파일 (성공/실패/타임아웃 등)
- 응답 지연 시뮬레이션 (실제 API와 비슷한 지연)
- 요청별 다른 Mock 응답 (파일 유형별, 사용자별 등)
