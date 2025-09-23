# Redis 세션 연동 가이드

## 개요
이 프로젝트는 Redis를 사용하여 Spring Security 로그인 세션을 관리합니다.

## 설정된 구성 요소

### 1. 의존성 추가 (build.gradle)
```gradle
implementation 'org.springframework.boot:spring-boot-starter-data-redis'
implementation 'org.springframework.session:spring-session-data-redis'
```

### 2. Redis 설정 (application.properties)
```properties
# Redis 설정
spring.data.redis.host=${REDIS_HOST:localhost}
spring.data.redis.port=${REDIS_PORT:6379}
spring.data.redis.password=${REDIS_PASSWORD:}
spring.data.redis.database=0
spring.data.redis.timeout=2000ms

# Spring Session Redis 설정
spring.session.store-type=redis
spring.session.redis.flush-mode=on_save
spring.session.timeout=3600s
```

### 3. 환경 변수 (.env)
```properties
# Docker 컨테이너로 연결할 경우
REDIS_HOST=redis-server
REDIS_PORT=6379
REDIS_PASSWORD=

# 로컬 Redis로 연결할 경우
# REDIS_HOST=localhost
# REDIS_PORT=6379
# REDIS_PASSWORD=
```

## Docker 컨테이너 실행

### 1. Docker Compose로 Redis 포함하여 실행
```bash
docker-compose up -d
```

### 2. 개별 서비스 확인
```bash
# Redis 컨테이너 상태 확인
docker ps | grep redis-server

# Redis 로그 확인
docker logs redis-server

# Spring Boot 애플리케이션 로그 확인
docker logs spring-app
```

## Redis 세션 테스트

### 1. Redis 연결 상태 확인
```bash
GET http://localhost:8080/api/redis/health
```

응답 예시:
```json
{
  "status": "UP",
  "ping": "PONG",
  "message": "Redis 연결 성공"
}
```

### 2. 세션 정보 조회
```bash
GET http://localhost:8080/api/redis/session-info
```

### 3. Redis에 저장된 세션 키 목록 조회
```bash
GET http://localhost:8080/api/redis/session-keys
```

### 4. 테스트 세션 데이터 생성
```bash
GET http://localhost:8080/api/redis/test-session
```

## Redis CLI로 세션 확인

### 1. Redis 컨테이너에 접속
```bash
docker exec -it redis-server redis-cli
```

### 2. 세션 키 조회
```redis
127.0.0.1:6379> KEYS spring:session:*
127.0.0.1:6379> KEYS *
```

### 3. 세션 데이터 조회
```redis
127.0.0.1:6379> HGETALL spring:session:sessions:[SESSION_ID]
```

## 세션 동작 방식

### 1. 로그인 시
- Spring Security가 사용자 인증 후 세션 생성
- 세션 정보가 Redis에 자동 저장
- 클라이언트에게 세션 쿠키 전송

### 2. 요청 시
- 클라이언트의 세션 쿠키를 통해 Redis에서 세션 조회
- 세션이 유효하면 인증된 사용자로 처리

### 3. 로그아웃 시
- Redis에서 해당 세션 데이터 삭제
- 클라이언트 세션 쿠키 무효화

## 장점

1. **고가용성**: 서버 재시작 시에도 세션 유지
2. **확장성**: 여러 서버 인스턴스 간 세션 공유 가능
3. **성능**: Redis의 빠른 메모리 기반 처리
4. **클러스터링**: 로드 밸런싱 환경에서 세션 일관성 보장

## 모니터링

### Redis 메모리 사용량 확인
```bash
docker exec redis-server redis-cli INFO memory
```

### 활성 세션 수 확인
```bash
docker exec redis-server redis-cli EVAL "return #redis.call('keys', 'spring:session:sessions:*')" 0
```

## 문제 해결

### 1. Redis 연결 실패
- Redis 컨테이너가 실행 중인지 확인
- 네트워크 연결 상태 확인
- 환경 변수 설정 확인

### 2. 세션 저장되지 않음
- Spring Session 설정 확인
- Redis 저장소 설정 확인
- 로그에서 오류 메시지 확인

### 3. 세션 만료 문제
- 세션 타임아웃 설정 확인
- Redis TTL 설정 확인