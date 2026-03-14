# Claude Reminder - 개발 계획서 (PLAN)

> **프로젝트명:** Claude Reminder — Apple Reminders Web Clone
> **작성일:** 2026-03-14
> **전략:** 단순한 것부터 동작하는 상태를 유지하며, 점진적으로 기능을 추가한다.
> **상세 스펙:** [SPEC.md](./SPEC.md) 참조

---

## 기술 스택 상세

### Backend

| 기술 | 버전 | 용도 | 비고 |
|------|------|------|------|
| **Java** | 25 | 언어 | Gradle toolchain 설정 |
| **Spring Boot** | 4.0.3 | 웹 프레임워크 | Jakarta 네임스페이스 (javax → jakarta) |
| **Spring Data JPA** | (Boot 관리) | ORM / DB 접근 | Hibernate 기반, Repository 패턴 |
| **Spring Security** | (Boot 관리) | 인증/인가 | SecurityFilterChain 방식 (WebSecurityConfigurerAdapter 제거됨) |
| **H2 Database** | (Boot 관리) | 인메모리 DB | 개발용, `jdbc:h2:mem:testdb`, 콘솔 `/h2-console` |
| **jjwt** | 0.12.6 | JWT 토큰 | jjwt-api + jjwt-impl + jjwt-jackson |
| **Lombok** | (Boot 관리) | 보일러플레이트 제거 | @Getter, @Builder, @NoArgsConstructor 등 |
| **Bean Validation** | (Boot 관리) | 입력값 검증 | @NotBlank, @Email, @Size 등 |

**백엔드 패키지 구조:**
```
src/main/java/tony/ai/claudereminder/
├── config/          # Security, CORS, Web 설정
├── security/        # JWT Provider, Filter, UserPrincipal
├── entity/          # JPA 엔티티 (User, Reminder, ReminderList)
├── enums/           # Priority enum
├── repository/      # Spring Data JPA 인터페이스
├── service/         # 비즈니스 로직
├── controller/      # REST API 엔드포인트
├── dto/request/     # 요청 DTO
├── dto/response/    # 응답 DTO
└── exception/       # 예외 처리
```

### Frontend

| 기술 | 버전 | 용도 | 비고 |
|------|------|------|------|
| **Next.js** | Latest (15+) | React 프레임워크 | App Router, Server Components |
| **TypeScript** | 5+ | 타입 안전성 | strict 모드 |
| **Tailwind CSS** | 4+ | 스타일링 | Apple Design Language 재현 |
| **Zustand** | 5+ | 상태 관리 | 경량, 간결한 API |
| **Axios** | 1+ | HTTP 클라이언트 | JWT 인터셉터, 자동 토큰 갱신 |
| **date-fns** | 4+ | 날짜 처리 | 가벼운 날짜 유틸리티 |
| **Lucide React** | Latest | 아이콘 | Apple SF Symbols와 유사한 선형 아이콘 |

**프론트엔드 디렉토리 구조:**
```
frontend/
├── app/                 # Next.js App Router 페이지
│   ├── login/           # 로그인
│   ├── signup/          # 회원가입
│   └── reminders/       # 메인 앱 (인증 필요)
├── components/          # UI 컴포넌트
│   ├── layout/          # Sidebar, MainContent, DetailPanel
│   ├── reminder/        # ReminderItem, ReminderList, ReminderForm
│   ├── list/            # ListItem, ListForm, ColorPicker
│   ├── smart-list/      # SmartListNav
│   ├── common/          # SearchBar, Modal, ThemeToggle, DatePicker
│   └── auth/            # LoginForm, SignupForm
├── stores/              # Zustand 스토어
├── hooks/               # Custom React Hooks
├── lib/                 # API 클라이언트, 유틸리티, 상수
├── types/               # TypeScript 타입 정의
└── styles/              # 글로벌 CSS, CSS 변수 (테마)
```

### Apple Reminders UI 재현 기술

| 항목 | 구현 방식 |
|------|----------|
| **폰트** | `-apple-system, 'SF Pro Display', 'Inter', system-ui` 폰트 스택 |
| **색상 (라이트)** | 사이드바 `#F2F2F7`, 메인 `#FFFFFF`, 텍스트 `#1C1C1E` |
| **색상 (다크)** | 사이드바 `#1C1C1E`, 메인 `#2C2C2E`, 텍스트 `#FFFFFF` |
| **시스템 색상** | 블루 `#007AFF`, 레드 `#FF3B30`, 오렌지 `#FF9500`, 그린 `#34C759` |
| **테마 전환** | CSS 변수 + `prefers-color-scheme` + 수동 토글 |
| **스마트 리스트** | 2열 그리드 카드, rounded-xl, 좌상단 아이콘 원, 우상단 카운트 |
| **체크박스** | 24px 원형, 리스트 색상 테두리, 완료 시 채움 + 체크마크 |
| **디테일 패널** | 오른쪽 슬라이드-인 (`transform` + `transition`) |
| **애니메이션** | `transition-all 200ms ease`, 완료 시 부드러운 페이드 |

---

## 개발 Phase 구분

> 각 Phase가 끝나면 **항상 동작하는 상태**를 유지한다.
> Phase 1에서 가장 단순한 백엔드 API가 동작하고, Phase를 거칠수록 기능이 추가된다.

---

## Phase 1: 뼈대 — 엔티티 + 리스트/리마인더 CRUD API (인증 없이)

> **목표:** 인증 없이 리스트와 리마인더의 기본 CRUD가 동작하는 REST API
> **검증:** curl로 리스트 생성 → 리마인더 생성/조회/수정/삭제 확인

### 1-1. 의존성 추가

**파일:** `build.gradle.kts`

추가할 의존성:
```kotlin
implementation("org.springframework.boot:spring-boot-starter-validation")
```

> Security와 JWT는 Phase 2에서 추가한다. 먼저 CRUD부터 동작시킨다.

### 1-2. Enum + 엔티티 생성

**생성 파일 (4개):**
| 파일 | 핵심 내용 |
|------|----------|
| `enums/Priority.java` | `NONE, LOW, MEDIUM, HIGH` |
| `entity/User.java` | UUID PK, email (unique), password, name, timestamps |
| `entity/ReminderList.java` | UUID PK, name, color, icon, isDefault, sortOrder, showCompleted, `@ManyToOne User` |
| `entity/Reminder.java` | UUID PK, title, notes, dueDate, dueTime, isCompleted, completedAt, priority, isFlagged, sortOrder, `@ManyToOne ReminderList`, `@ManyToOne User` |

- 모든 엔티티에 `@EntityListeners(AuditingEntityListener.class)` + `@CreatedDate` / `@LastModifiedDate`
- `application.yml`에 `spring.jpa.open-in-view: false` 추가

### 1-3. Repository 생성

**생성 파일 (3개):**
| 파일 | 주요 메서드 |
|------|-----------|
| `repository/UserRepository.java` | `findByEmail`, `existsByEmail` |
| `repository/ReminderListRepository.java` | `findByUserIdOrderBySortOrder`, `countRemindersByListId` |
| `repository/ReminderRepository.java` | `findByListIdAndIsCompleted`, 스마트리스트 쿼리들, `searchByTitleOrNotes` |

### 1-4. DTO 생성

**생성 파일 (~10개):**
- `dto/request/`: `ReminderCreateRequest`, `ReminderUpdateRequest`, `ListCreateRequest`, `ListUpdateRequest`, `ReorderRequest`
- `dto/response/`: `ReminderResponse`, `ListResponse`, `SmartListCountResponse`, `ApiResponse`

> Auth 관련 DTO는 Phase 2에서 추가한다.

### 1-5. 예외 처리

**생성 파일 (4개):**
- `exception/GlobalExceptionHandler.java` — `@RestControllerAdvice`
- `exception/ResourceNotFoundException.java`
- `exception/DuplicateResourceException.java`
- `exception/UnauthorizedException.java`

### 1-6. Service + Controller (리스트)

**생성 파일 (2개):**
- `service/ReminderListService.java` — 생성, 조회, 수정, 삭제, 순서변경
- `controller/ReminderListController.java` — `GET/POST/PUT/DELETE /api/lists`

> Phase 1에서는 userId를 하드코딩된 테스트 유저로 처리한다.
> Phase 2에서 인증이 추가되면 `@AuthenticationPrincipal`로 교체한다.

### 1-7. Service + Controller (리마인더)

**생성 파일 (2개):**
- `service/ReminderService.java` — CRUD, 완료 토글, 깃발 토글, 순서변경
- `controller/ReminderController.java` — `GET/POST/PUT/PATCH/DELETE /api/reminders`

### 1-8. Service + Controller (스마트 리스트 + 검색)

**생성 파일 (3개):**
- `service/SmartListService.java` — today, scheduled, all, flagged, completed, counts 집계
- `controller/SmartListController.java` — `GET /api/smart-lists/*`
- `controller/SearchController.java` — `GET /api/search?q=`

### 1-9. 테스트 유저 자동 생성 (DataInitializer)

**생성 파일 (1개):**
- `config/DataInitializer.java` — `CommandLineRunner`, 서버 시작 시 테스트 유저 + 기본 리스트 자동 생성

### 1-10. 빌드 & 테스트

```bash
./gradlew build
./gradlew bootRun
# curl로 CRUD 동작 확인
```

**Phase 1 완료 기준:**
- [x] `./gradlew build` 성공
- [x] 리스트 CRUD API 동작 (`/api/lists`)
- [x] 리마인더 CRUD + 완료/깃발 토글 동작 (`/api/reminders`)
- [x] 스마트 리스트 5종 조회 동작 (`/api/smart-lists/*`)
- [x] 검색 동작 (`/api/search?q=`)
- [x] H2 콘솔에서 데이터 확인 가능

---

## Phase 2: 인증 — JWT 로그인/회원가입

> **목표:** Phase 1의 API에 JWT 인증을 씌운다. 모든 API가 토큰 필요.
> **검증:** 회원가입 → 로그인 → 토큰으로 API 호출 확인

### 2-1. 의존성 추가

**파일:** `build.gradle.kts`

추가할 의존성:
```kotlin
implementation("org.springframework.boot:spring-boot-starter-security")
implementation("io.jsonwebtoken:jjwt-api:0.12.6")
runtimeOnly("io.jsonwebtoken:jjwt-impl:0.12.6")
runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.12.6")
```

### 2-2. application.yml 보안 설정 추가

```yaml
app:
  jwt:
    secret: <base64-encoded-256bit-key>
    access-token-expiration: 1800000    # 30분
    refresh-token-expiration: 604800000 # 7일
```

### 2-3. JWT + Security 구현

**생성 파일 (5개):**
| 파일 | 핵심 내용 |
|------|----------|
| `security/JwtTokenProvider.java` | 토큰 생성(access/refresh), 검증, userId 추출 |
| `security/JwtAuthenticationFilter.java` | `OncePerRequestFilter`, Authorization 헤더에서 Bearer 토큰 추출 |
| `security/UserPrincipal.java` | `UserDetails` 구현, User 엔티티 래핑 |
| `config/SecurityConfig.java` | `SecurityFilterChain`, CORS, CSRF 비활성화, `/api/auth/**` 공개 |
| `config/WebConfig.java` | CORS 전역 설정 (`localhost:3000` 허용) |

### 2-4. Auth DTO 추가

**생성 파일 (3개):**
- `dto/request/SignUpRequest.java` — email, password(@Size min=8), name
- `dto/request/LoginRequest.java` — email, password
- `dto/response/AuthResponse.java` — accessToken, refreshToken, tokenType
- `dto/response/UserResponse.java` — id, email, name

### 2-5. Auth Service + Controller

**생성 파일 (2개):**
- `service/AuthService.java` — 회원가입(BCrypt + 기본 리스트 생성), 로그인, 토큰 갱신
- `controller/AuthController.java` — `POST /api/auth/signup, login, refresh, logout`, `GET /api/auth/me`

### 2-6. 기존 Controller를 인증 방식으로 전환

- Phase 1의 하드코딩 userId → `@AuthenticationPrincipal UserPrincipal` 으로 교체
- 데이터 소유권 검증 추가 (본인의 리스트/리마인더만 접근 가능)

### 2-7. DataInitializer 수정

- 테스트 유저 비밀번호를 BCrypt로 해시하여 저장
- 로그인 가능한 상태로 유지

### 2-8. 빌드 & 테스트

```bash
./gradlew build
./gradlew bootRun
# 1) 회원가입 → 2) 로그인(토큰 받기) → 3) 토큰으로 CRUD 호출
```

**Phase 2 완료 기준:**
- [x] 회원가입/로그인 동작, JWT 발급
- [x] 토큰 없이 API 호출 시 401 반환
- [x] 토큰으로 모든 CRUD 정상 동작
- [x] Refresh Token으로 Access Token 갱신

---

## Phase 3: 프론트엔드 기반 — Next.js 초기화 + 인증 UI

> **목표:** Next.js 프로젝트 생성, 로그인/회원가입 화면이 동작
> **검증:** 브라우저에서 회원가입 → 로그인 → 메인 화면 리다이렉트

### 3-1. Next.js 프로젝트 생성

```bash
npx create-next-app@latest frontend --typescript --tailwind --app --src-dir=false
cd frontend
npm install zustand axios date-fns lucide-react
```

### 3-2. Tailwind + 글로벌 CSS 설정

**파일:** `styles/globals.css`
- CSS 변수 정의 (라이트/다크 모드 색상)
- Apple 시스템 폰트 스택 적용
- 기본 리셋 + 스크롤바 스타일

**파일:** `tailwind.config.ts`
- Apple 색상 (systemBlue, systemRed 등) 커스텀 색상 등록
- 폰트 패밀리 확장

### 3-3. API 클라이언트 + 유틸리티

**생성 파일 (3개):**
- `lib/api.ts` — Axios 인스턴스, baseURL `http://localhost:8080/api`, JWT 인터셉터 (자동 토큰 첨부 + 401시 refresh 시도)
- `lib/auth.ts` — localStorage에서 토큰 저장/조회/삭제
- `lib/constants.ts` — 12색 프리셋 배열, 아이콘 목록

### 3-4. TypeScript 타입 정의

**생성 파일 (3개):**
- `types/auth.ts` — `User`, `LoginRequest`, `SignUpRequest`, `AuthResponse`
- `types/reminder.ts` — `Reminder`, `ReminderCreateRequest`, `Priority` enum
- `types/list.ts` — `ReminderList`, `ListCreateRequest`, `SmartListCounts`

### 3-5. Zustand 스토어

**생성 파일 (4개):**
- `stores/authStore.ts` — user, tokens, login/signup/logout actions
- `stores/reminderStore.ts` — reminders 배열, CRUD actions
- `stores/listStore.ts` — lists 배열, CRUD actions, counts
- `stores/uiStore.ts` — selectedListId, selectedReminderId, detailPanelOpen, theme

### 3-6. 로그인/회원가입 페이지

**생성 파일:**
- `app/layout.tsx` — 루트 레이아웃, 폰트, ThemeProvider
- `app/page.tsx` — 인증 여부에 따라 `/login` 또는 `/reminders`로 리다이렉트
- `app/login/page.tsx` — Apple 스타일 로그인 카드
- `app/signup/page.tsx` — Apple 스타일 회원가입 카드
- `components/auth/LoginForm.tsx`
- `components/auth/SignupForm.tsx`

**Apple 스타일 인증 UI:**
- 깨끗한 화이트/다크 배경에 중앙 정렬 카드
- 큰 타이틀 ("로그인" / "회원가입")
- 둥근 모서리 입력 필드 (rounded-lg)
- 시스템 블루 버튼 (rounded-lg, font-semibold)
- 에러 메시지는 빨간색 작은 텍스트

**Phase 3 완료 기준:**
- [x] `npm run dev`로 프론트엔드 실행
- [x] 회원가입 폼 → 백엔드 API 호출 → 성공 시 로그인 페이지로
- [x] 로그인 폼 → JWT 발급 → localStorage 저장 → `/reminders`로 이동
- [x] 미인증 시 `/login`으로 리다이렉트

---

## Phase 4: 메인 레이아웃 — 3-Column + 사이드바

> **목표:** Apple Reminders의 3단 레이아웃이 화면에 보인다. 사이드바에서 리스트 선택 가능.
> **검증:** 로그인 후 사이드바(스마트 리스트 + 내 리스트)가 보이고, 리스트 클릭 시 메인 영역 전환

### 4-1. 3-Column 레이아웃

**생성 파일:**
- `app/reminders/layout.tsx` — 인증 가드 + `flex` 컨테이너 (Sidebar 280px | Main flex-1 | DetailPanel 350px)
- `app/reminders/page.tsx` — 메인 뷰 (selectedList에 따라 콘텐츠 렌더링)
- `components/layout/Sidebar.tsx` — 좌측 사이드바
- `components/layout/MainContent.tsx` — 중앙 콘텐츠 영역 (빈 상태 화면 포함)
- `components/layout/DetailPanel.tsx` — 우측 디테일 패널 (처음엔 빈 스켈레톤)

### 4-2. 사이드바 — 스마트 리스트

**생성 파일:**
- `components/smart-list/SmartListNav.tsx`

**Apple Reminders 스마트 리스트 카드 구현:**
```
┌────────────┐ ┌────────────┐
│ 🔵    12   │ │ 🔴     5   │
│ 오늘       │ │ 예정       │
├────────────┤ ├────────────┤
│ ⚫    28   │ │ 🟠     3   │
│ 전체       │ │ 깃발 표시  │
└────────────┘ └────────────┘
┌────────────────────────────┐
│ ⚪                     8   │
│ 완료됨                     │
└────────────────────────────┘
```
- 2열 CSS Grid (`grid-cols-2`)
- 각 카드: `rounded-2xl`, `p-3`, 흰색(라이트)/`#2C2C2E`(다크) 배경
- 좌상단: 색상별 원형 아이콘 (28px)
- 우상단: 카운트 숫자 (font-bold, text-2xl)
- 하단: 이름 (text-sm, text-gray-500)

### 4-3. 사이드바 — 내 리스트

**생성 파일:**
- `components/list/ListItem.tsx`

**구현:**
- 색상 원(12px) + 리스트 이름 + 우측 카운트 배지
- 선택 시 배경 하이라이트 (시스템 블루 배경, 흰색 텍스트)
- hover 시 살짝 배경 변경

### 4-4. 검색바

**생성 파일:**
- `components/common/SearchBar.tsx`
- 사이드바 최상단, 돋보기 아이콘 + 둥근 입력 필드
- 타이핑 시 디바운스(300ms) 후 검색 API 호출

**Phase 4 완료 기준:**
- [x] 3-column 레이아웃 정상 렌더링
- [x] 스마트 리스트 5개 카드 표시 + 카운트 숫자 연동
- [x] 내 리스트 목록 표시 + 리스트 클릭 시 선택 상태 변경
- [x] 검색바 입력 시 검색 결과 표시

---

## Phase 5: 리마인더 목록 — 조회 + 생성 + 완료

> **목표:** 리스트를 선택하면 리마인더 목록이 표시되고, 새 리마인더 추가 및 완료 토글이 된다.
> **검증:** 리스트 선택 → 리마인더 목록 표시 → "+" 클릭 → 제목 입력 → Enter → 추가됨 → 체크박스 클릭 → 완료

### 5-1. 리마인더 목록 표시

**생성 파일:**
- `components/reminder/ReminderList.tsx` — 리마인더 배열 렌더링, 빈 상태 화면
- `components/reminder/ReminderItem.tsx` — 원형 체크박스 + 제목 + 마감일 + 깃발 + ⓘ 버튼

**Apple 스타일 리마인더 행:**
- 리스트 헤더: 리스트 이름 (text-3xl, font-bold, 리스트 색상)
- 각 행: 왼쪽 체크박스(원형, 리스트 색상 테두리) → 제목 → 우측에 마감일 배지/깃발/ⓘ
- 행 구분: 가는 구분선 (`border-b border-gray-200`)
- hover 시 배경 `bg-gray-50` (라이트) / `bg-white/5` (다크)

### 5-2. 인라인 리마인더 추가

**생성 파일:**
- `components/reminder/ReminderForm.tsx`

**구현:**
- "리마인더 추가" 버튼 클릭 → 목록 맨 위에 인라인 텍스트 입력 필드 표시
- Enter 키 → API 호출 → 리마인더 생성 → 계속 입력 가능 (연속 생성)
- Escape 키 → 입력 취소

### 5-3. 완료 토글 + 완료 섹션

- 체크박스 클릭 → `PATCH /api/reminders/{id}/complete` 호출
- 완료 시: 원이 리스트 색상으로 채워지고 체크마크 표시 → 잠시 후 완료 섹션으로 이동
- 하단 "완료됨 (N)" 접기/펼치기 영역
- 완료된 항목은 취소선 + 연한 텍스트

### 5-4. 우선순위 배지

**생성 파일:**
- `components/reminder/PriorityBadge.tsx`
- `!` (파랑), `!!` (노랑), `!!!` (빨강) 표시

**Phase 5 완료 기준:**
- [x] 리스트 선택 시 해당 리스트의 리마인더 목록 표시
- [x] 스마트 리스트 선택 시 필터된 리마인더 표시
- [x] 인라인 추가 동작 (Enter로 생성, 연속 입력)
- [x] 체크박스 완료 토글 동작
- [x] 완료 섹션 접기/펼치기

---

## Phase 6: 디테일 패널 — 리마인더 상세 편집

> **목표:** 리마인더의 ⓘ 버튼 클릭 시 우측 디테일 패널에서 모든 속성을 편집할 수 있다.
> **검증:** ⓘ 클릭 → 패널 슬라이드-인 → 제목/메모/날짜/우선순위/깃발/리스트 수정 → 자동 저장

### 6-1. 디테일 패널 구현

**수정 파일:**
- `components/layout/DetailPanel.tsx` — 완전한 편집 폼 구현

**구현 항목:**
| 필드 | UI 컴포넌트 |
|------|-----------|
| 제목 | 큰 텍스트 입력 (`text-xl font-semibold`) |
| 메모 | 멀티라인 textarea, 자동 높이 조절 |
| 날짜 | DatePicker 컴포넌트 |
| 시간 | 시간 입력 (TimePicker) |
| 우선순위 | 세그먼트 컨트롤 (없음 / ! / !! / !!!) |
| 깃발 | Apple 스타일 토글 스위치 |
| 리스트 | 드롭다운 (색상 원 + 이름) |
| 삭제 | 하단 빨간색 "리마인더 삭제" 버튼 |

- 슬라이드-인 애니메이션: `transform translateX(100%)` → `translateX(0)`, `transition-transform 300ms ease`
- 변경 시 자동 저장 (디바운스 500ms)

### 6-2. 날짜 선택기

**생성 파일:**
- `components/common/DatePicker.tsx` — 간단한 날짜 입력 (input type="date" 래핑)

### 6-3. 인라인 제목 편집

- 메인 리스트에서 리마인더 제목 클릭 → 인라인 편집 모드
- Enter 또는 blur 시 저장

**Phase 6 완료 기준:**
- [x] ⓘ 클릭 시 디테일 패널 슬라이드-인
- [x] 제목, 메모, 날짜/시간, 우선순위, 깃발, 리스트 변경 가능
- [x] 변경 사항 자동 저장
- [x] 삭제 버튼 동작
- [x] 메인 목록에서 인라인 제목 편집

---

## Phase 7: 리스트 관리 — 생성/수정/삭제 + 테마

> **목표:** 사이드바에서 리스트를 추가/수정/삭제할 수 있고, 다크/라이트 모드 전환이 가능하다.
> **검증:** "리스트 추가" → 이름/색상/아이콘 선택 → 생성 → 수정 → 삭제 테스트

### 7-1. 리스트 생성/수정 모달

**생성 파일:**
- `components/list/ListForm.tsx` — 모달 형태, 이름 입력 + ColorPicker + 아이콘 선택
- `components/list/ColorPicker.tsx` — 12색 원형 그리드 (4x3)
- `components/common/Modal.tsx` — 범용 모달 래퍼 (backdrop blur, 중앙 정렬)

**Apple 스타일 모달:**
- backdrop blur + 어둡게
- 둥근 모서리 카드 (`rounded-2xl`)
- 상단: 원형 프리뷰 (선택한 색상 + 아이콘)
- 중앙: 이름 입력
- 하단: 12색 그리드, 취소/완료 버튼

### 7-2. 리스트 삭제

- 리스트 우클릭 또는 편집 모달에서 삭제 버튼
- 확인 다이얼로그: "이 리스트의 모든 리마인더가 삭제됩니다"
- 기본 리스트(`isDefault=true`)는 삭제 불가

### 7-3. 다크/라이트 모드

**생성 파일:**
- `components/common/ThemeToggle.tsx`

**구현:**
- `prefers-color-scheme` 미디어 쿼리로 시스템 설정 자동 감지
- 사이드바 하단에 토글 아이콘 (☀️ / 🌙)
- `<html>` 태그에 `class="dark"` 토글
- Tailwind `dark:` 변형으로 모든 컴포넌트 대응
- 선택값 localStorage 저장

**Phase 7 완료 기준:**
- [x] 리스트 추가 모달에서 이름/색상/아이콘 선택 후 생성
- [x] 리스트 수정 가능
- [x] 리스트 삭제 시 확인 후 삭제 (기본 리스트 보호)
- [x] 다크/라이트 모드 토글 동작
- [x] 시스템 테마 자동 감지

---

## Phase 간 의존 관계

```
Phase 1 (백엔드 CRUD)
  └─→ Phase 2 (인증 추가)
        └─→ Phase 3 (프론트엔드 기반 + 인증 UI)
              └─→ Phase 4 (3-Column 레이아웃 + 사이드바)
                    └─→ Phase 5 (리마인더 목록 + 생성 + 완료)
                          ├─→ Phase 6 (디테일 패널)
                          └─→ Phase 7 (리스트 관리 + 테마)
```

> Phase 6과 Phase 7은 서로 독립적이며 병렬 진행 가능하다.

---

## 파일 생성 총 요약

| 구분 | 파일 수 | Phase |
|------|---------|-------|
| **백엔드 - 엔티티/Enum** | 4 | 1 |
| **백엔드 - Repository** | 3 | 1 |
| **백엔드 - DTO** | ~12 | 1, 2 |
| **백엔드 - Exception** | 4 | 1 |
| **백엔드 - Service** | 5 | 1, 2 |
| **백엔드 - Controller** | 6 | 1, 2 |
| **백엔드 - Security/Config** | 6 | 1, 2 |
| **프론트 - 페이지** | 6 | 3, 4 |
| **프론트 - 레이아웃** | 3 | 4 |
| **프론트 - 리마인더 컴포넌트** | 4 | 5 |
| **프론트 - 리스트 컴포넌트** | 3 | 4, 7 |
| **프론트 - 공통 컴포넌트** | 5 | 4, 6, 7 |
| **프론트 - 스토어** | 4 | 3 |
| **프론트 - 타입/유틸** | 6 | 3 |
| **합계** | **~70개** | |
