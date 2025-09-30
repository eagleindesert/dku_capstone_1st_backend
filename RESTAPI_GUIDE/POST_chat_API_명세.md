# 채팅 메시지 처리 API 명세서

## API 개요
채팅 기능을 위한 REST API로, MongoDB 세션 기반 채팅 시스템과 연동하여 사용자 메시지를 처리하고 LLM 응답을 반환합니다.

---

## POST /api/chat

### 기본 정보
- **URL**: `/api/chat`
- **Method**: POST
- **Content-Type**: application/x-www-form-urlencoded 또는 multipart/form-data
- **인증**: 불필요 (공개 API)
- **설명**: 사용자의 채팅 메시지를 받아 LLM 처리 후 응답을 반환합니다.

### 요청 파라미터
| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| sessionId | string | Y | 세션 ID 또는 컨텍스트 ID |
| message | string | Y | 사용자 메시지 내용 |

### 처리 과정
1. **세션 ID 검증**: 전달받은 세션 ID의 유효성 확인
2. **메시지 처리**: MainService2Logic을 통한 메시지 처리
3. **LLM 연동**: AI 모델을 통한 응답 생성
4. **MongoDB 저장**: 채팅 세션에 메시지 및 응답 저장
5. **응답 반환**: 처리된 LLM 응답 반환

### 응답

#### 성공 응답 (200 OK)
```json
{
  "sessionId": "chat_session_001",
  "response: ": "안녕하세요! 파일 분석 결과에 대해 질문이 있으시면 언제든지 말씀해 주세요."
}
```

**응답 필드 설명**
| 필드 | 타입 | 설명 |
|------|------|------|
| sessionId | string | 요청에서 전달받은 세션 ID |
| response:  | string | LLM이 생성한 응답 메시지 |

#### 서버 오류 응답 (500 Internal Server Error)
```json
{
  "success": false,
  "error": "CHAT_ERROR",
  "message": "채팅 처리 중 오류가 발생했습니다: 구체적인 오류 메시지"
}
```

**에러 응답 필드 설명**
| 필드 | 타입 | 설명 |
|------|------|------|
| success | boolean | 요청 처리 성공 여부 (항상 false) |
| error | string | 에러 코드 (CHAT_ERROR 또는 INTERNAL_ERROR) |
| message | string | 상세 에러 메시지 |

### 사용 예시

**POSTMAN 사용**

### 세션 연동 방식

#### 기존 세션 연결
- 파일 분석(`POST /api/upload`) 완료 후 생성된 세션 ID 사용
- 해당 세션의 분석 컨텍스트를 바탕으로 대화 진행

### 에러 처리

#### 주요 에러 상황
1. **세션 ID 오류**: 잘못된 형식의 세션 ID
2. **LLM 연동 오류**: AI 모델 호출 실패

#### 에러 코드
| 에러 코드 | 설명 | HTTP 상태 |
|-----------|------|-----------|
| CHAT_ERROR | 채팅 처리 중 일반적인 오류 | 500 |
| INTERNAL_ERROR | 서버 내부 오류 | 500 |

