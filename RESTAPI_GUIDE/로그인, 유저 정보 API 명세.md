# 로그인, 유저 정보 API 명세서

## 개요
REST API 기반 인증 컨트롤러로, JSON 요청/응답을 통해 로그인, 회원가입, 사용자 정보 조회 등의 인증 관련 기능을 제공합니다.

**Base URL**: `/api/auth`  
**Content-Type**: `application/json`

---

## API 엔드포인트

### 1. 로그인 API

#### `POST /api/auth/login`

사용자 인증을 수행하고 세션을 생성합니다.

**요청**
- **Method**: POST
- **Content-Type**: application/json
- **URL**: `/api/auth/login`

**요청 Body**
```json
{
  "username": "string",
  "password": "string"
}
```

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| username | string | Y | 사용자명 |
| password | string | Y | 비밀번호 |

**응답**

**성공 응답 (200 OK)**
```json
{
  "result": "success",
  "message": "로그인 성공",
  "user": {
    "id": "string",
    "username": "string",
    "name": "string",
    "email": "string",
    "role": "string"
  },
  "sessionId": "string"
}
```

**실패 응답 (401 Unauthorized)**
```json
{
  "result": "error",
  "message": "로그인 실패: 인증 실패 메시지"
}
```

---

### 2. 로그아웃 API

#### `POST /api/auth/logout`

현재 사용자의 세션을 종료합니다.

**요청**
- **Method**: POST
- **URL**: `/api/auth/logout`

**응답**

**성공 응답 (200 OK)**
```json
{
  "result": "success",
  "message": "로그아웃 성공"
}
```

**실패 응답 (500 Internal Server Error)**
```json
{
  "result": "error",
  "message": "로그아웃 실패: 오류 메시지"
}
```

---

### 3. 회원가입 API

#### `POST /api/auth/register`

새로운 사용자 계정을 생성합니다.

**요청**
- **Method**: POST
- **Content-Type**: application/json
- **URL**: `/api/auth/register`

**요청 Body**
```json
{
  "username": "string",
  "password": "string",
  "email": "string",
  "name": "string"
}
```

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| username | string | Y | 사용자명 (고유값) |
| password | string | Y | 비밀번호 |
| email | string | Y | 이메일 주소 |
| name | string | Y | 사용자 실명 |

**응답**

**성공 응답 (200 OK)**
```json
{
  "result": "success",
  "message": "회원가입이 완료되었습니다.",
  "user": {
    "id": "string",
    "username": "string",
    "name": "string",
    "email": "string",
    "role": "string"
  }
}
```

**실패 응답 (400 Bad Request)**
```json
{
  "error": "오류 메시지 (예: 사용자명은 필수입니다.)"
}
```

**실패 응답 (500 Internal Server Error)**
```json
{
  "error": "서버 오류가 발생했습니다."
}
```

---

### 4. 현재 사용자 정보 조회 API

#### `GET /api/auth/me`

현재 로그인된 사용자의 정보를 조회합니다.

**요청**
- **Method**: GET
- **URL**: `/api/auth/me`
- **인증**: 세션 기반 인증 필요

**응답**

**성공 응답 (200 OK)**
```json
{
  "result": "success",
  "user": {
    "id": "string",
    "username": "string",
    "name": "string",
    "email": "string",
    "role": "string",
    "level": "string"
  }
}
```

**실패 응답 (401 Unauthorized)**
```json
{
  "error": "로그인이 필요합니다."
}
```

---

### 5. 로그인 상태 확인 API

#### `GET /api/auth/status`

현재 사용자의 인증 상태를 확인합니다.

**요청**
- **Method**: GET
- **URL**: `/api/auth/status`

**응답**

**인증된 사용자 (200 OK)**
```json
{
  "authenticated": true,
  "username": "string",
  "role": "string"
}
```

**미인증 사용자 (200 OK)**
```json
{
  "authenticated": false
}
```

---

### 6. 사용자 레벨 설정 API

#### `POST /api/auth/setlevel`

현재 로그인된 사용자의 난이도 레벨을 설정합니다. 설정된 레벨은 H2 데이터베이스와 Redis 세션 모두에 저장됩니다.

**요청**
- **Method**: POST
- **URL**: `/api/auth/setlevel`
- **Content-Type**: application/x-www-form-urlencoded
- **인증**: 세션 기반 인증 필요

**요청 Parameters**
```
level=string
```

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| level | string | Y | 사용자 레벨 (novice, intermediate, expert, auto 중 하나) |

**허용되는 레벨 값**
- `novice`: 초보자 수준
- `intermediate`: 중급자 수준
- `expert`: 전문가 수준
- `auto`: 자동 조정

**응답**

**성공 응답 (200 OK)**
```json
{
  "status": "success",
  "message": "사용자 레벨이 업데이트되었습니다.",
  "level": "novice"
}
```

**실패 응답 (400 Bad Request) - 레벨 누락**
```json
{
  "error": "level은 필수입니다."
}
```

**실패 응답 (400 Bad Request) - 유효하지 않은 레벨**
```json
{
  "error": "유효하지 않은 level입니다. (허용값: novice, intermediate, expert, auto)"
}
```

**실패 응답 (401 Unauthorized) - 미인증 사용자**
```json
{
  "error": "로그인이 필요합니다."
}
```

**예시**
```bash
# curl 사용 예시
curl -X POST "http://localhost:8080/api/auth/setlevel?level=intermediate" \
  -H "Cookie: SESSION=your-session-id"

# JavaScript fetch 사용 예시
fetch('/api/auth/setlevel?level=expert', {
  method: 'POST',
  credentials: 'include'
})
.then(response => response.json())
.then(data => console.log(data));
```

---

## 공통 사항

### 인증 방식
- **세션 기반 인증**: 로그인 성공 시 서버에서 세션을 생성하고 클라이언트는 세션 쿠키를 통해 인증 상태를 유지

### 에러 처리
- 입력값 검증 오류: 400 Bad Request
- 인증 실패: 401 Unauthorized  
- 서버 내부 오류: 500 Internal Server Error

### 보안 고려사항
- 비밀번호는 암호화되어 저장 (UserService에서 처리)

---

## 사용 예시

**POSTMAN 사용**