# 🚀 Trendy Spring Boot Common Backend

현대적인 Spring Boot 3.x 기반의 백엔드 공통 설계 프로젝트입니다.

## 📋 주요 특징

### 🏗️ 현대적인 아키텍처
- **Clean Architecture** & **Hexagonal Architecture** 적용
- **Domain-Driven Design (DDD)** 패턴
- **Reactive Programming** with WebFlux
- **Event-Driven Architecture** 지원

### 🛠️ 최신 기술 스택
- **Spring Boot 3.2.1** (Java 21)
- **Spring WebFlux** (Reactive Web)
- **R2DBC** (Reactive Database Connectivity)
- **PostgreSQL** (Primary Database)
- **Redis** (Cache & Session)
- **JWT** (Authentication)
- **MapStruct** (Object Mapping)
- **Flyway** (Database Migration)

### 🔒 보안 & 인증
- JWT 기반 인증/인가
- Spring Security 통합
- 토큰 블랙리스트 관리
- CORS 설정

### 📊 모니터링 & 로깅
- **Spring Boot Actuator**
- **Micrometer + Prometheus**
- **Distributed Tracing**
- 구조화된 로깅
- 헬스체크 엔드포인트

### 📖 API 문서화
- **OpenAPI 3.0** (Swagger)
- 자동 API 문서 생성
- 인터랙티브 API 테스트

## 🚀 빠른 시작

### 1. 필수 요구사항
- Java 21+
- Maven 3.6+
- Docker & Docker Compose

### 2. 데이터베이스 실행
```bash
docker-compose up -d postgresql redis
```

### 3. 애플리케이션 실행
```bash
./mvnw spring-boot:run
```

### 4. 전체 스택 실행 (Docker)
```bash
docker-compose up -d
```

## 📡 API 엔드포인트

### 🔐 인증 API
- `POST /api/v1/auth/login` - 로그인
- `POST /api/v1/auth/refresh` - 토큰 갱신
- `POST /api/v1/auth/logout` - 로그아웃

### 👥 사용자 API
- `POST /api/v1/users` - 사용자 생성
- `GET /api/v1/users/{id}` - 사용자 조회
- `GET /api/v1/users` - 전체 사용자 조회
- `PUT /api/v1/users/{id}` - 사용자 수정
- `DELETE /api/v1/users/{id}` - 사용자 삭제
- `PATCH /api/v1/users/{id}/deactivate` - 사용자 비활성화

### 📊 모니터링
- `GET /health` - 헬스체크
- `GET /actuator/health` - 상세 헬스체크
- `GET /actuator/metrics` - 메트릭
- `GET /actuator/prometheus` - Prometheus 메트릭

### 📖 API 문서
- `GET /swagger-ui.html` - Swagger UI
- `GET /api-docs` - OpenAPI 스펙

## 🏗️ 프로젝트 구조

```
src/main/java/com/trendy/common/
├── application/          # 애플리케이션 서비스 계층
│   ├── auth/            # 인증 서비스
│   └── user/            # 사용자 서비스
├── config/              # 설정 클래스
├── domain/              # 도메인 계층
│   ├── common/          # 공통 도메인
│   └── user/            # 사용자 도메인
├── infrastructure/      # 인프라스트럭처 계층
│   ├── exception/       # 예외 처리
│   ├── security/        # 보안 설정
│   └── util/           # 유틸리티
└── presentation/        # 프레젠테이션 계층
    ├── auth/           # 인증 컨트롤러
    ├── common/         # 공통 응답
    └── user/           # 사용자 컨트롤러
```

## 🔧 환경 설정

### application.yml 프로필
- `local` - 로컬 개발 환경
- `dev` - 개발 서버 환경
- `prod` - 운영 환경

### 환경 변수
```bash
# Database
DB_HOST=localhost
DB_PORT=5432
DB_NAME=commondb
DB_USERNAME=admin
DB_PASSWORD=password

# Redis
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=

# JWT
JWT_SECRET=mySecretKey1234567890123456789012345678901234567890
```

## 🧪 테스트

### 단위 테스트 실행
```bash
./mvnw test
```

### 통합 테스트 실행
```bash
./mvnw verify
```

### 테스트 커버리지
```bash
./mvnw jacoco:report
```

## 📦 빌드 & 배포

### JAR 빌드
```bash
./mvnw clean package
```

### Docker 이미지 빌드
```bash
docker build -t trendy-springboot-common .
```

### 운영 배포
```bash
docker-compose -f docker-compose.prod.yml up -d
```

## 🤝 기여하기

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 라이선스

이 프로젝트는 MIT 라이선스 하에 있습니다. 자세한 내용은 [LICENSE](LICENSE) 파일을 참조하세요.

## 👥 개발팀

- **Trendy Team** - *Initial work* - [contact@trendy.com](mailto:contact@trendy.com)

## 🙏 감사의 말

- Spring Boot Team
- Reactive Streams Initiative
- All contributors and supporters
