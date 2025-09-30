# ChatsOfUser API 명세서

## API 개요
사용자별 채팅 세션 관리를 위한 API입니다. 로그인된 사용자의 채팅 세션 목록 조회 및 특정 세션의 메시지 내용을 확인할 수 있습니다.

**Base URL**: `/api/chats-of-user`  
**인증**: 필수 (로그인된 사용자만 접근 가능)

---

## 1. GET /api/chats-of-user/my-sessions

### 기본 정보
- **URL**: `/api/chats-of-user/my-sessions`
- **Method**: GET
- **인증**: 필수 (세션 기반 인증)
- **설명**: 현재 로그인한 사용자의 모든 채팅 세션 목록을 조회합니다.

### 요청
- **Headers**: 
  - `Cookie: JSESSIONID=세션ID` (세션 쿠키 필요)
- **Parameters**: 없음

### 응답

#### 성공 응답 (200 OK)
```json
{
  "username": "user123",
  "totalChats": 5,
  "chatSessions": [
    {
      "id": "64f7b1234567890abcdef123",
      "username": "user123",
      "sessionId": "chat_session_001",
      "fileName": "suspicious_file.exe",
      "createdAt": "2025-09-30T10:30:00Z",
      "updatedAt": "2025-09-30T10:35:00Z"
    },
    {
      "id": "64f7b1234567890abcdef124",
      "username": "user123",
      "sessionId": "chat_session_002",
      "fileName": "malware_sample.dll",
      "createdAt": "2025-09-29T14:20:00Z",
      "updatedAt": "2025-09-29T14:25:00Z"
    }
  ]
}
```

#### 인증 실패 응답 (401 Unauthorized)
```json
{
  "error": "로그인이 필요합니다."
}
```

#### 서버 오류 응답 (500 Internal Server Error)
```json
{
  "error": "서버 오류가 발생했습니다."
}
```

### 사용 예시
```bash
curl -X GET http://localhost:8080/api/chats-of-user/my-sessions \
  -H "Cookie: JSESSIONID=세션쿠키값"
```

---

## 2. GET /api/chats-of-user/session/{sessionId}

### 기본 정보
- **URL**: `/api/chats-of-user/session/{sessionId}`
- **Method**: GET
- **인증**: 필수 (세션 기반 인증)
- **설명**: 특정 세션 ID에 해당하는 채팅 메시지 내용을 조회합니다.

### 요청
- **Headers**: 
  - `Cookie: JSESSIONID=세션ID` (세션 쿠키 필요)
- **Path Parameters**:

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| sessionId | string | Y | 조회할 채팅 세션 ID |

### 응답

#### 성공 응답 (200 OK)
```json
{
  "sessionId": "chat_session_001",
  "messages": [
    {
      "id": "msg_001",
      "sender": "system",
      "content": "파일 분석이 완료되었습니다.",
      "timestamp": "2025-09-30T10:30:00Z",
      "messageType": "analysis_result"
    },
    {
      "id": "msg_002",
      "sender": "user",
      "content": "이 파일이 안전한가요?",
      "timestamp": "2025-09-30T10:32:00Z",
      "messageType": "user_message"
    },
    {
      "id": "msg_003",
      "sender": "assistant",
      "content": "분석 결과 이 파일은 악성코드로 판단됩니다. 즉시 격리하시기 바랍니다.",
      "timestamp": "2025-09-30T10:32:30Z",
      "messageType": "assistant_response"
    }
  ]
}
```

#### 인증 실패 응답 (401 Unauthorized)
```json
{
  "error": "로그인이 필요합니다."
}
```

#### 권한 없음 응답 (403 Forbidden)
```json
{
  "error": "접근 권한이 없습니다."
}
```

#### 세션 없음 응답 (404 Not Found)
```json
{
  "error": "채팅 세션을 찾을 수 없습니다."
}
```

#### 메시지 없음 응답 (404 Not Found)
```json
{
  "error": "채팅 메시지를 찾을 수 없습니다."
}
```

#### 서버 오류 응답 (500 Internal Server Error)
```json
{
  "error": "서버 오류가 발생했습니다."
}
```

### 보안 검증
1. **인증 확인**: 로그인된 사용자인지 확인
2. **소유권 확인**: 요청한 세션이 현재 사용자의 것인지 확인
3. **존재 확인**: ChatsOfUser 테이블과 ChatSession 테이블 모두에서 데이터 존재 확인

### 사용 예시
```bash
curl -X GET http://localhost:8080/api/chats-of-user/session/chat_session_001 \
  -H "Cookie: JSESSIONID=세션쿠키값"
```

---

## 공통 사항

### 인증 방식
- **세션 기반 인증**: Spring Security SecurityContext 사용
- **자동 인증 확인**: 모든 엔드포인트에서 로그인 상태 자동 검증

### 데이터 구조
- **ChatsOfUser**: 사용자-세션 매핑 정보 저장
- **ChatSession**: 실제 채팅 메시지 내용 저장
- **이중 검증**: 두 테이블 모두에서 데이터 존재 확인

### 에러 처리
- **401**: 인증되지 않은 사용자
- **403**: 권한이 없는 접근 시도
- **404**: 요청한 리소스가 존재하지 않음
- **500**: 서버 내부 오류

### JavaScript 사용 예시

#### 세션 목록 조회
```javascript
fetch('/api/chats-of-user/my-sessions', {
  method: 'GET',
  credentials: 'include' // 세션 쿠키 포함
})
.then(response => response.json())
.then(data => {
  console.log('내 채팅 세션:', data.chatSessions);
  console.log('총 채팅 수:', data.totalChats);
});
```

#### 특정 세션 메시지 조회
```javascript
const sessionId = 'chat_session_001';
fetch(`/api/chats-of-user/session/${sessionId}`, {
  method: 'GET',
  credentials: 'include' // 세션 쿠키 포함
})
.then(response => response.json())
.then(data => {
  console.log('채팅 메시지:', data.messages);
});
```