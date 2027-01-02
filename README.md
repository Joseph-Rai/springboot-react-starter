# 🧱 Spring Boot + React 실무형 스타터

> "Hello World"가 아니라, 새 서비스·사이드 프로젝트를 시작할 때 **바로 복사해서 쓰는 실무 골격**.
> Spring Boot 4.2 + React 19(Vite) + TanStack Query 기반의 백엔드/프론트엔드 스타터 템플릿입니다.
>
> 이 스타터 위에 만든 실제 서비스: **[Oxstone PDF OCR](https://pdf.oxstone.net)** — 파일이 서버로 전송되지 않는 무료 PDF 변환 · 글자 인식 웹앱

- **Backend**: Spring Boot 4.2.1, Java 17, Gradle 9.9(wrapper), Spring Data JPA, SpringDoc OpenAPI 3 (Swagger UI), H2(로컬/테스트)
- **Frontend**: React 19.3, TypeScript, Vite 7, TanStack Query 5, React Router 7, Axios
- **핵심 내용**
  - 공통 감사 컬럼 6종 `BaseEntity` + `@SQLRestriction` / `@SQLDelete` Soft Delete + `AuditorAware`
  - Primary / Secondary **멀티 DataSource** 분리 스켈레톤
  - 공통 응답 래퍼(`ApiResponse`) + 전역 예외 처리(`GlobalExceptionHandler`)
  - `/api/v1` API 버저닝 + Swagger 문서
  - 커서(Cursor) 페이지네이션
  - `standaloneSetup` / `mock()+new` / `@DataJpaTest` 테스트 골격
  - Vite 프록시, 개발 전용 CORS(`WebDevConfig`), 단일 서버 배포용 SPA 포워딩(`SpaRoutingInterceptor`)
  - `LoginPage` + `AuthLayout` 인증 가드, TanStack Query 커스텀 훅(`useAuth`, `useSamples`)
  - Axios 인스턴스 + 요청/응답 인터셉터(401 처리 포함)

---

## 1. 아키텍처 한눈에 보기

```
springboot-react-starter/
├── backend/                     # Spring Boot 4.2 (Gradle 9, Java 17)
│   ├── build.gradle
│   ├── gradlew / gradlew.bat
│   └── src
│       ├── main
│       │   ├── java/com/example/starter
│       │   │   ├── StarterApplication.java
│       │   │   ├── config/              # WebConfig, WebDevConfig, SpaRoutingInterceptor,
│       │   │   │                        # MultiDataSourceConfig, JpaAuditConfig, SwaggerConfig
│       │   │   ├── common/
│       │   │   │   ├── entity/BaseEntity.java
│       │   │   │   ├── response/ApiResponse.java
│       │   │   │   └── exception/       # ErrorCode, BusinessException, GlobalExceptionHandler
│       │   │   └── domain/
│       │   │       ├── auth/            # AuthController, AuthService, AuthSession, dto
│       │   │       └── sample/          # Sample, SampleRepository, SampleService, SampleController, dto
│       │   └── resources/               # application.yml, application-dev.yml
│       └── test
│           ├── java/com/example/starter # SampleControllerTest, SampleServiceTest, SampleRepositoryTest
│           └── resources/application-test.yml
└── frontend/                    # React 19 + TypeScript + Vite
    ├── vite.config.ts           # server.proxy: /api → http://localhost:8080
    ├── index.html
    └── src
        ├── api/                 # client.ts(axios + 인터셉터), auth.ts, samples.ts
        ├── hooks/               # queryKeys.ts, useAuth.ts, useSamples.ts (TanStack Query)
        ├── layouts/             # AuthLayout.tsx (인증 가드)
        ├── pages/               # LoginPage.tsx, SamplePage.tsx
        ├── App.tsx              # React Router 라우팅
        └── main.tsx             # QueryClientProvider + BrowserRouter
```

### 1-1. 요청 흐름 — 로컬 개발 (프록시 + 개발 CORS)

```
[브라우저] ──(http://localhost:5173)──▶ [Vite dev server]
        │                                  │  /api/**  → proxy (changeOrigin: true)
        │                                  ▼
        └──── 정적 자산/HTML ◀──── [Vite]   [Spring Boot :8080]
                                            ├─ /api/v1/**       → Controller → Service → Repository
                                            ├─ /swagger-ui.html → Swagger UI
                                            └─ WebDevConfig(@Profile("dev")): CORS 허용
```

- 브라우저는 **항상 5173(Vite) 같은 출처**로 요청하고, Vite 가 `/api` 요청을 `http://localhost:8080`으로 프록시한다. 그래서 로컬 개발에서는 사실상 CORS 가 필요 없다.
- `WebDevConfig`는 `@Profile("dev")`에서만 활성화되며 `http://localhost:5173`, `http://127.0.0.1:5173` 출처를 허용한다. 프록시 없이 프론트를 띄우거나 다른 도구에서 8080을 직접 호출할 때를 위한 개발 편의 설정이다. **운영 환경에는 CORS 설정이 포함되지 않는다.**

### 1-2. 요청 흐름 — 단일 서버 배포 (SPA 포워딩)

```
[브라우저] ──(http://서버:8080)──▶ [Spring Boot jar (8080)]
   │                                   ├─ /api/v1/**, /swagger-ui/**, /v3/api-docs/**  → API / 문서
   │                                   ├─ /assets/**, 확장자가 있는 정적 파일           → static 리소스
   │                                   └─ 그 외 GET 요청 (예: /, /samples, /login)
   │                                        → SpaRoutingInterceptor: forward:/index.html
   └──── index.html + JS/CSS ◀──────────────┘  (브라우저 URL 유지, 200 응답)
                └─ React Router 가 화면 전환 담당
```

- `cd frontend && npm run build` → Vite `build.outDir` 설정으로 `backend/src/main/resources/static/`에 **직접 출력**(`emptyOutDir: true`로 이전 해시 파일 정리) → `cd backend && ./gradlew bootJar` → 별도 복사 없이 **jar 하나**에 정적 자산이 들어간다.
- 운영에서는 프론트와 API가 같은 출처(8080)라 **CORS 설정이 필요 없다.**
- `SpaRoutingInterceptor`는 `GET` 요청 중 아래를 제외하고 `forward:/index.html` 처리한다.
  - 제외 경로: `/api/**`, `/swagger-ui/**`, `/v3/api-docs/**`, `/actuator/**`, `/error`
  - 제외 확장자: `.js`, `.mjs`, `.css`, `.png`, `.jpg`, `.svg`, `.ico`, `.json`, `.woff2`, `.html` 등 정적 확장자
  - **redirect 대신 forward**를 쓰는 이유: 주소창 URL이 바뀌지 않고(예: `/samples` 그대로) 응답도 한 번(200)으로 끝나기 때문이다. `.html` 확장자도 제외 목록에 있어 포워딩된 요청이 다시 인터셉터를 타도 무한 루프가 나지 않는다.
- `/assets/**`는 해시가 붙은 Vite 산출물이므로 1년 캐시(immutable), `index.html` 등 나머지는 `no-cache`로 설정했다.

---

## 2. 설계 결정과 이유

### 2-1. `BaseEntity` + JPA Auditing — 공통 감사 컬럼 6종

| 컬럼 | 의미 | 채우는 방법 |
| --- | --- | --- |
| `INPUT_DT` | 등록일시 | `@CreatedDate` |
| `INPUT_USER_ID` | 등록자 ID | `@CreatedBy` (`AuditorAware`) |
| `TIME_STAMP` | 수정일시 | `@LastModifiedDate` |
| `LAST_USER_ID` | 수정자 ID | `@LastModifiedBy` (`AuditorAware`) |
| `DEL_YN` | 삭제 여부 (`N`/`Y`) | Soft Delete 플래그 (기본 `N`) |
| `COMMENTS` | 비고 | 직접 설정 |

- 실무(한국 SI/사내 시스템)에서 자주 쓰는 감사 컬럼 6종을 `@MappedSuperclass`로 한 곳에 모았다. 도메인 엔티티는 `BaseEntity`만 상속하면 된다.
- `JpaAuditConfig`의 `AuditorAware<String>`은 현재 **HttpSession의 로그인 사용자**(`AUTH_USER`)를 꺼내고, 요청이 없는 배치/스케줄러 컨텍스트에서는 `"system"`을 기록한다. Spring Security를 붙이면 같은 빈에서 `SecurityContextHolder`를 조회하도록 바꾸면 된다(코드에 주석 예시 포함).
- `@EnableJpaAuditing`은 `StarterApplication`이 아니라 별도 `@Configuration`(`JpaAuditConfig`)에 두었다. 메인 클래스에 두면 슬라이스 테스트(`@WebMvcTest` 등)에서 JPA 관련 빈이 없어 실패하는 흔한 문제를 피할 수 있다.

### 2-2. Soft Delete — `@SQLRestriction` + `@SQLDelete` (`@Where`가 아닌 이유)

```java
@Entity
@SQLRestriction("DEL_YN = 'N'")
@SQLDelete(sql = "UPDATE SAMPLE SET DEL_YN = 'Y', TIME_STAMP = CURRENT_TIMESTAMP WHERE ID = ?")
public class Sample extends BaseEntity { ... }
```

- **`@SQLRestriction`**: Hibernate 6.3부터 기존 `@Where`는 deprecated 되었고 `@SQLRestriction`이 공식 대체다(Hibernate 7.4 = Spring Boot 4.2). 모든 SELECT에 `DEL_YN = 'N'` 조건이 자동으로 붙어, Repository 파생 쿼리/JPQL 어디서든 삭제된 행이 조회되지 않는다.
- **`@SQLDelete`**: `repository.delete(entity)` 호출 시 실제 `DELETE` 대신 `UPDATE ... SET DEL_YN = 'Y'`를 실행한다. 조회 쿼리를 하나하나 신경 쓰지 않아도 Soft Delete가 일관되게 동작한다.
- **주의할 점**
  - `@SQLRestriction`은 **native query에는 적용되지 않는다.** 삭제된 행까지 조회해야 하는 관리 화면 등에서는 native query 또는 별도 쿼리를 사용한다.
  - `@SQLDelete`의 UPDATE 문에는 감사 컬럼 자동 갱신이 없다. 수정자까지 남기고 싶다면 `BaseEntity.softDelete()` + JPA 변경 감지를 쓰거나 UPDATE 문에 컬럼을 추가한다.
  - 상속 관계에서 `@SQLRestriction`은 하위 엔티티에도 그대로 상속된다.

### 2-3. 멀티 DataSource — Primary / Secondary 분리 스켈레톤

- `MultiDataSourceConfig`에서 `spring.datasource.primary.*`, `spring.datasource.secondary.*` 설정으로 각각 `HikariDataSource`를 만든다. Primary에 `@Primary`를 붙여 JPA auto-configuration이 기본으로 Primary를 사용한다.
- Secondary DataSource는 빈으로 등록만 해 두었고, 실제로 JPA/MyBatis를 연결할 때 필요한 절차(Secondary 전용 `EntityManagerFactory`/`JpaTransactionManager`/`@EnableJpaRepositories`, Primary 쪽 명시적 빈 정의, 트랜잭션 매니저 이름 지정)는 클래스 주석에 확장 가이드로 정리했다.
- 두 DB를 한 트랜잭션으로 묶는 분산 트랜잭션은 범위 밖이다(Spring Boot 3에서 `ChainedTransactionManager` 제거됨).

### 2-4. 공통 응답 + 전역 예외

- 모든 API는 `ApiResponse<T>`로 감싸 내려준다. 성공 시 `success: true, data, message: "OK"`, 실패 시 `success: false, data: null, message, code`.
- 비즈니스 예외는 `BusinessException(ErrorCode)`를 던지면 `GlobalExceptionHandler`가 `ErrorCode`의 HTTP 상태와 코드로 변환한다.
- `@Valid` 검증 실패(`MethodArgumentNotValidException`), `ConstraintViolationException`, JSON 파싱 실패(`HttpMessageNotReadableException`), 예상치 못한 예외(`Exception`)도 모두 같은 형식으로 변환한다.
- 프론트의 Axios 응답 인터셉터(`src/api/client.ts`)도 이 형식을 전제로 에러를 `ApiError`로 정규화한다.

### 2-5. API 버저닝 + Swagger

- 모든 API 경로는 `/api/v1/**`로 시작한다. 향후 호환성 깨지는 변경이 있으면 `/api/v2`를 병행한다.
- SpringDoc OpenAPI 3(`springdoc-openapi-starter-webmvc-ui:3.3.1`)로 Swagger UI를 `/swagger-ui.html`에서 제공한다. 컨트롤러에는 `@Tag`, `@Operation`, DTO에는 `@Schema`로 문서를 붙였다.

### 2-6. 인증 스켈레톤 (세션 기반 데모)

- `POST /api/v1/auth/login` → 세션에 로그인 사용자 저장, `GET /api/v1/auth/me` → 세션 사용자 반환(없으면 401), `POST /api/v1/auth/logout` → 세션 무효화.
- **데모 계정**: `demo` / `demo1234` (`AuthService`의 placeholder). 실제 서비스에서는 `UserRepository` + `PasswordEncoder`(또는 Spring Security + JWT/OAuth2)로 교체한다. API 계약과 프론트 훅은 그대로 유지할 수 있다.
- 프론트
  - `useMe()`로 현재 사용자 조회 → `AuthLayout`이 로딩/미인증(→ `/login` 리다이렉트, 원래 경로는 `state.from`에 보관)/인증됨(`<Outlet context={{ user }} />`)을 처리한다.
  - `useLogin()`은 성공 시 `queryKeys.auth.me()` 캐시를 채우고, `useLogout()`은 `queryClient.clear()`로 캐시를 비운다.
  - 401 응답은 Axios 인터셉터가 `/login`으로 보낸다(로그인 요청 자체의 401은 제외해 "아이디/비밀번호 오류" 메시지를 그대로 보여준다).
- **주의(스켈레톤 범위)**: 현재 백엔드 API(`/api/v1/samples` 등)에는 서버 측 인증 가드가 없다. 화면은 `AuthLayout`으로 보호되지만, 운영에 나가기 전에는 Spring Security 등으로 API 접근을 반드시 보호해야 한다(로드맵 참고).

### 2-7. TanStack Query — 키 분리와 무효화

- `src/hooks/queryKeys.ts`에 `auth`, `samples` 키 팩토리를 모아 두었다. 무효화 범위를 한 곳에서 관리한다.
  - 생성/삭제 성공 → `invalidateQueries({ queryKey: queryKeys.samples.all })`
  - 수정 성공 → 목록(`lists()`) + 해당 상세(`detail(id)`)만 무효화
- 커서 페이지네이션은 `useInfiniteQuery`로 구현했다. API의 `nextCursor`/`hasNext`를 `getNextPageParam`에 그대로 연결해 `fetchNextPage()`("더 보기")로 이어서 불러온다.

### 2-8. 테스트 전략

| 계층 | 도구 | 이유 |
| --- | --- | --- |
| Controller | `MockMvcBuilders.standaloneSetup` | `@WebMvcTest`보다 가볍고 빠르다. 컨트롤러 + `GlobalExceptionHandler`만 명시적으로 등록해 HTTP 계층(매핑·검증·직렬화·상태코드)만 검증한다. 시큐리티 필터·JPA·DataSource 등 무관한 컨텍스트가 끌려오지 않는다. |
| Service | `mock()` + `new` 생성자 주입 | Spring 컨텍스트 없이 의존성을 직접 갈아끼워 비즈니스 규칙(커서 계산, size 정규화, 예외)만 빠르게 검증한다. |
| Repository | `@DataJpaTest` + H2 | 엔티티 매핑, 감사 컬럼 자동 채움, `@SQLRestriction`/`@SQLDelete` 동작을 실제 SQL로 검증한다. `@Import(JpaAuditConfig.class)`로 Auditing을 활성화하며, Secondary DataSource용 **커스텀 테스트 애노테이션** 확장 방법은 `SampleRepositoryTest` 주석에 정리했다. |

### 2-9. Spring Boot 4.2 · Gradle 9 · React 19 업그레이드 메모

- **Spring Boot 4 모듈화**: `spring-boot-starter-web` → `spring-boot-starter-webmvc`로 이름이 바뀌었고, 테스트는 기술별 test starter(`spring-boot-starter-webmvc-test`, `spring-boot-starter-data-jpa-test`)를 쓴다. `@DataJpaTest`는 `org.springframework.boot.data.jpa.test.autoconfigure`, `DataSourceProperties`는 `org.springframework.boot.jdbc.autoconfigure` 패키지로 이동했다.
- **Gradle 9.9.4 + 네이티브 BOM**: Spring Boot 4.2는 Gradle 8.14+ 또는 9.x를 요구한다. `io.spring.dependency-management` 플러그인은 Gradle 9.x를 지원하지 않아(1.1.7 = 8.x까지) 제거하고, `platform(SpringBootPlugin.BOM_COORDINATES)`로 Spring Boot BOM을 가져와 의존성 버전을 관리한다.
- **Jackson 3**: Spring Boot 4의 기본 JSON 라이브러리는 Jackson 3(`tools.jackson`)다. 날짜/시간 직렬화 설정은 `spring.jackson.datatype.datetime.write-dates-as-timestamps`으로 옮겨졌다(기본값 `false` = ISO-8601 문자열).
- **SpringDoc 3.3.x**: `springdoc-openapi-starter-webmvc-ui:3.3.1`은 Spring Boot 4.2.x 호환 라인이다(swagger-core 3.0 / Jackson 3).
- **React 19.3**: `react`/`react-dom` `^19.3.0`, `@types/react` `^19.3.4`, `@types/react-dom` `^19.3.0`. 기존 컴포넌트·훅 코드는 변경 없이 typecheck/build를 통과한다.

---

## 3. 실행 방법

### 사전 요구사항

- JDK 17 이상 (Spring Boot 4.2 요구사항: Java 17 ~ 27)
- Node.js 20.19 이상 (또는 22.12 이상, Vite 7 요구사항) · npm 포함
- Gradle은 저장소에 포함된 wrapper(9.9.4)로 자동 다운로드된다.

### 3-1. 백엔드 실행 (로컬 개발)

```bash
cd backend
./gradlew bootRun
```

- 프로필을 지정하지 않으면 `spring.profiles.default: dev`로 동작한다. (H2 인메모리 DB 2개 + 개발용 CORS)
- API 서버: <http://localhost:8080>
- Swagger UI: <http://localhost:8080/swagger-ui.html>
- API 문서 JSON: <http://localhost:8080/v3/api-docs>

### 3-2. 프론트엔드 실행 (로컬 개발)

```bash
cd frontend
npm install
npm run dev
```

- <http://localhost:5173> 접속 → `demo` / `demo1234`로 로그인
- `/api` 요청은 `vite.config.ts`의 `server.proxy`로 `http://localhost:8080`에 전달된다.
- 프록시에서 `ECONNREFUSED ::1:8080` 오류가 나면(Node 17+가 `localhost`를 IPv6 `::1`로 먼저 해석하는 경우), `vite.config.ts`의 `target`을 `http://127.0.0.1:8080`으로 바꾼다.

### 3-3. 테스트 / 빌드 검증

```bash
# 백엔드 테스트 (Controller / Service / Repository)
cd backend
./gradlew test

# 프론트엔드 타입 체크 + 프로덕션 빌드
cd frontend
npm run typecheck
npm run build
```

### 3-4. 단일 서버 배포 (frontend + backend 한 번에)

```bash
# 1) 프론트 빌드 — Vite 가 backend/src/main/resources/static 으로 직접 출력한다
cd frontend
npm run build

# 2) 정적 리소스가 포함된 실행 가능한 jar 빌드 (별도 복사 태스크 없음)
cd ../backend
./gradlew bootJar

# 3) 운영 프로필로 실행 (DB 접속 정보는 환경 변수 또는 application-prod.yml 로 주입)
java -jar build/libs/springboot-react-starter-backend-0.1.0.jar --spring.profiles.active=prod
```

운영 환경 설정은 환경 변수로 주입할 수 있다. (예)

```bash
SPRING_PROFILES_ACTIVE=prod
SPRING_DATASOURCE_PRIMARY_URL=jdbc:mysql://db-primary:3306/app?useSSL=false
SPRING_DATASOURCE_PRIMARY_USERNAME=app
SPRING_DATASOURCE_PRIMARY_PASSWORD=****
SPRING_DATASOURCE_PRIMARY_DRIVER_CLASS_NAME=com.mysql.cj.jdbc.Driver
SPRING_DATASOURCE_SECONDARY_URL=jdbc:mysql://db-secondary:3306/app
SPRING_DATASOURCE_SECONDARY_USERNAME=app
SPRING_DATASOURCE_SECONDARY_PASSWORD=****
SPRING_JPA_HIBERNATE_DDL_AUTO=validate
```

> 운영 DB 드라이버(예: `com.mysql:mysql-connector-j`)는 `backend/build.gradle`의 `runtimeOnly`에 추가한다. 레포에는 로컬/테스트용 `com.h2database:h2`만 들어 있다.

---

## 4. API 요약

| 메서드 | 경로 | 설명 |
| --- | --- | --- |
| POST | `/api/v1/auth/login` | 로그인 (세션 생성) |
| POST | `/api/v1/auth/logout` | 로그아웃 (세션 무효화) |
| GET | `/api/v1/auth/me` | 현재 로그인 사용자 (미인증 시 401) |
| GET | `/api/v1/samples?cursor={nextCursor}&size=20` | 샘플 목록 (커서 페이지네이션) |
| GET | `/api/v1/samples/{id}` | 샘플 단건 조회 |
| POST | `/api/v1/samples` | 샘플 생성 (201) |
| PUT | `/api/v1/samples/{id}` | 샘플 수정 |
| DELETE | `/api/v1/samples/{id}` | 샘플 삭제 (Soft Delete) |

**공통 응답 예시**

```json
{
  "success": true,
  "data": {
    "content": [
      { "id": 2, "title": "첫 번째 샘플", "content": "본문", "inputDt": "2026-01-01T12:00:00", "timeStamp": "2026-01-01T12:00:00" }
    ],
    "nextCursor": 2,
    "hasNext": true,
    "size": 20
  },
  "message": "OK",
  "code": null,
  "timestamp": "2026-01-01T12:00:00"
}
```

**오류 응답 예시**

```json
{
  "success": false,
  "data": null,
  "message": "샘플을 찾을 수 없습니다. id=999",
  "code": "COMMON_404",
  "timestamp": "2026-01-01T12:00:00"
}
```

---

## 5. 새로운 도메인 추가하기 (체크리스트)

1. `domain/<name>/` 아래에 `Entity`(BaseEntity 상속 + `@SQLRestriction("DEL_YN = 'N'")` + `@SQLDelete`), `Repository`, `Service`, `Controller`, `dto/`를 만든다.
2. 컨트롤러 경로는 `/api/v1/<name>`으로 시작하고 응답은 `ApiResponse.ok(...)`로 감싼다.
3. 비즈니스 예외는 `ErrorCode`에 항목을 추가하고 `BusinessException`을 던진다. (`GlobalExceptionHandler`가 자동 변환)
4. 테스트 3종(Controller standaloneSetup / Service mock()+new / Repository @DataJpaTest)을 같은 패턴으로 추가한다.
5. 프론트: `src/api/<name>.ts` → `src/hooks/queryKeys.ts`에 키 추가 → `src/hooks/use<Name>.ts` 훅 → `src/pages/` 화면 → `src/App.tsx` 라우트 등록(AuthLayout 하위).

---

## 6. 향후 로드맵

- [ ] Spring Security + JWT(또는 OAuth2) 인증으로 교체, `AuditorAware`를 `SecurityContext` 연동으로 변경
- [ ] Secondary DataSource에 실제 JPA/MyBatis 연결 예제(주문/배치 등) 추가
- [ ] 공통 코드/페이징 외 검색 조건(QueryDSL) 예제 추가
- [ ] `@ControllerAdvice` 기반 에러 코드 문서 자동화 및 OpenAPI에 보안 스킴(Bearer) 적용
- [ ] Testcontainers(MySQL) 기반 Repository 통합 테스트 예제 추가
- [ ] GitHub Actions CI (`./gradlew test`, `npm run build`) 및 Dockerfile / docker-compose
- [ ] 프론트 폼 검증(react-hook-form + zod), 다국어(i18n) 예제
