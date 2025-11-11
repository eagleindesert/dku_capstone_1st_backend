# PostgreSQL 마이그레이션 가이드

## 개요
이 가이드는 H2 데이터베이스에서 PostgreSQL로 마이그레이션하는 방법을 설명합니다.

## 변경 사항

### 1. build.gradle
- PostgreSQL JDBC 드라이버 추가
```gradle
runtimeOnly 'org.postgresql:postgresql'
```

### 2. docker-compose.yml
- PostgreSQL 서비스 추가
- spring-app의 depends_on에 postgresql-db 추가

### 3. application.properties
- PostgreSQL 데이터소스 설정
- Hibernate Dialect를 PostgreSQL용으로 변경

## 설정 방법

### 환경 변수 설정 (선택사항)

`./env/.env` 파일에 다음 환경 변수를 추가할 수 있습니다:

```bash
# PostgreSQL 설정 (기본값 사용하려면 생략 가능)
POSTGRES_URL=jdbc:postgresql://postgresql-db:5432/capstone_db
POSTGRES_USER=capstone_user
POSTGRES_PASSWORD=capstone_password
```

> 환경 변수를 설정하지 않으면 application.properties의 기본값이 사용됩니다.

### PostgreSQL 비밀번호 변경 (권장)

보안을 위해 프로덕션 환경에서는 비밀번호를 변경하세요:

1. `docker-compose.yml`에서 POSTGRES_PASSWORD 변경
2. `.env` 파일 또는 `application.properties`에서 동일한 비밀번호로 설정

## 실행 방법

### PostgreSQL 사용

```powershell
# Docker Compose로 모든 서비스 시작 (PostgreSQL 포함)
docker-compose up -d

# 로그 확인
docker-compose logs -f spring-app

# PostgreSQL 컨테이너 상태 확인
docker-compose ps postgresql-db
```

### H2로 다시 전환하기 (개발/테스트용)

필요한 경우 H2로 다시 전환할 수 있습니다:

1. `application.properties` 파일에서:
   - PostgreSQL 설정 주석 처리
   - H2 설정 주석 해제
   - JPA Dialect를 H2Dialect로 변경

2. `docker-compose.yml`의 spring-app depends_on에서 postgresql-db 제거

## 데이터베이스 접속 정보

### PostgreSQL
- **호스트**: localhost (Docker 외부) / postgresql-db (Docker 내부)
- **포트**: 5432
- **데이터베이스**: capstone_db
- **사용자**: capstone_user
- **비밀번호**: capstone_password

### 접속 도구
- **pgAdmin**: PostgreSQL GUI 도구
- **DBeaver**: 범용 데이터베이스 도구
- **psql**: PostgreSQL CLI 클라이언트

```powershell
# psql로 접속 (Docker 컨테이너 내부)
docker exec -it postgresql-db psql -U capstone_user -d capstone_db
```

## 데이터 마이그레이션

### 기존 H2 데이터를 PostgreSQL로 이전

1. **H2에서 데이터 내보내기**:
   ```sql
   -- H2 콘솔 (http://localhost:8082)에서 실행
   SCRIPT TO 'backup.sql';
   ```

2. **PostgreSQL로 데이터 가져오기**:
   - SQL 스크립트를 PostgreSQL 문법에 맞게 수정
   - pgAdmin이나 psql로 실행

3. **또는 애플리케이션 레벨에서**:
   - JPA를 사용하므로 `spring.jpa.hibernate.ddl-auto=update` 설정으로
   - 애플리케이션이 자동으로 테이블을 생성합니다

## 주의사항

### SQL 문법 차이
H2와 PostgreSQL은 일부 SQL 문법이 다릅니다:

- **AUTO_INCREMENT**: PostgreSQL에서는 `SERIAL` 또는 `IDENTITY` 사용
- **대소문자**: PostgreSQL은 대소문자를 구분합니다 (따옴표 사용 시)
- **함수**: 일부 H2 전용 함수는 PostgreSQL에서 다를 수 있습니다

### JPA Entity 확인
- `@GeneratedValue` 전략이 PostgreSQL과 호환되는지 확인
- 대부분의 경우 `GenerationType.IDENTITY` 또는 `GenerationType.AUTO`가 작동합니다

## 트러블슈팅

### 연결 오류
```
org.postgresql.util.PSQLException: Connection refused
```
- PostgreSQL 컨테이너가 실행 중인지 확인: `docker-compose ps`
- 포트 충돌 확인: 5432 포트가 이미 사용 중인지 확인

### 인증 오류
```
PSQLException: FATAL: password authentication failed
```
- .env 파일의 POSTGRES_PASSWORD와 docker-compose.yml의 POSTGRES_PASSWORD가 일치하는지 확인
- application.properties의 비밀번호 설정 확인

### 테이블 생성 오류
- `spring.jpa.hibernate.ddl-auto` 설정 확인
- Entity 클래스의 어노테이션 확인

## 성능 최적화 (선택사항)

PostgreSQL 컨테이너 리소스 제한:

```yaml
postgresql-db:
  image: postgres:16-alpine
  deploy:
    resources:
      limits:
        cpus: '1'
        memory: 1G
      reservations:
        cpus: '0.5'
        memory: 512M
```

## 백업 방법

### 정기 백업 스크립트

```powershell
# 백업 생성
docker exec postgresql-db pg_dump -U capstone_user capstone_db > backup_$(Get-Date -Format "yyyyMMdd_HHmmss").sql

# 백업 복원
Get-Content backup_20250111_120000.sql | docker exec -i postgresql-db psql -U capstone_user -d capstone_db
```

## 추가 리소스

- [PostgreSQL 공식 문서](https://www.postgresql.org/docs/)
- [Spring Data JPA with PostgreSQL](https://spring.io/guides/gs/accessing-data-jpa/)
- [Docker PostgreSQL 이미지](https://hub.docker.com/_/postgres)
