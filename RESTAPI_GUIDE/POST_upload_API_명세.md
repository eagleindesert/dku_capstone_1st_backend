# 파일 업로드 및 분석 API 명세서

## API 개요
파일을 업로드하고 악성코드 분석을 수행하는 핵심 API입니다. 분석 완료 후 자동으로 채팅 세션에 결과가 저장됩니다.

---

## POST /api/upload

### 기본 정보
- **URL**: `/api/upload`
- **Method**: POST
- **Content-Type**: multipart/form-data
- **인증**: 선택적 (로그인된 사용자는 세션 DB에 자동 연동)

### 요청 파라미터
| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| file | MultipartFile | Y | 분석할 파일 |

### 분석 워크플로우
1. **파일 업로드** - 멀티파트 파일 수신
2. **해시 계산** - 파일의 SHA-256 해시 생성
3. **VirusTotal 분석** - 외부 API를 통한 악성코드 데이터베이스 조회
4. **LLM 분석** - AI 기반 고도화된 악성코드 행위 분석
5. **최종 보고서 생성** - 분석 결과 종합 및 문서화
6. **채팅 세션 자동 저장** - MongoDB에 결과 저장 및 사용자 연동

### 응답

#### 성공 응답 (200 OK)
```json
{
  "sessionId": "64f7b1234567890abcdef123",
  "fileInfo": {
    "fileName": "suspicious_file.exe",
    "fileSize": 1024000,
    "fileHash": "sha256_hash_value",
    "uploadTime": "2025-09-30T10:30:00Z"
  },
  "analysisResult": {
    "virusTotalResult": {
      "positives": 5,
      "total": 70,
      "permalink": "https://virustotal.com/file/...",
      "scanDate": "2025-09-30T10:31:00Z"
    },
    "llmAnalysis": {
      "riskLevel": "HIGH",
      "riskScore": 8.5,
      "behaviors": [
        "파일 시스템 접근",
        "네트워크 통신",
        "레지스트리 수정"
      ],
      "summary": "이 파일은 악성 행위 패턴을 보입니다..."
    },
    "overallAssessment": {
      "verdict": "MALICIOUS",
      "confidence": 0.95,
      "recommendation": "격리 및 삭제 권장"
    }
  },
  "chatIntegration": {
    "enabled": true,
    "sessionId": "64f7b1234567890abcdef123",
    "savedToChat": true
  },
  "timestamp": 1696071000000
}
```

#### 분석 오류 응답 (400 Bad Request)
```json
{
  "success": false,
  "errorCode": "VIRUS_TOTAL_ERROR",
  "message": "VirusTotal API 호출 중 오류가 발생했습니다",
  "timestamp": 1696071000000,
  "chatIntegration": {
    "enabled": false
  }
}
```

#### 서버 오류 응답 (500 Internal Server Error)
```json
{
  "success": false,
  "errorCode": "INTERNAL_ERROR",
  "message": "서버 내부 오류가 발생했습니다",
  "timestamp": 1696071000000,
  "chatIntegration": {
    "enabled": false
  }
}
```

### 사용자 인증별 동작

#### 로그인한 사용자
- 분석 결과가 사용자의 채팅 세션에 자동 저장 
- 추후 채팅 이력에서 분석 결과 로그 조회 가능

#### 비인증 사용자 (익명)
- 파일 분석 기능은 정상 동작
- 익명이므로 채팅 세션 연동은 수행되지 않음
- 물론 /api/upload를 통한 분석 결과와 /api/chat은 사용 가능

### 에러 코드 상세

| 에러 코드 | 설명 | HTTP 상태 |
|-----------|------|-----------|
| FILE_UPLOAD_ERROR | 파일 업로드 실패 | 400 |
| HASH_CALCULATION_ERROR | 해시 계산 실패 | 400 |
| VIRUS_TOTAL_ERROR | VirusTotal API 오류 | 400 |
| LLM_ANALYSIS_ERROR | LLM 분석 오류 | 400 |
| REPORT_GENERATION_ERROR | 보고서 생성 오류 | 400 |
| INTERNAL_ERROR | 서버 내부 오류 | 500 |

### 사용 예시

**POSTMAN 사용**