# Claude Reminder - 세부 작업 체크리스트

> **전략:** 각 Phase 완료 시 항상 동작하는 상태를 유지한다.
> **참조:** [PLAN.md](./PLAN.md) | [SPEC.md](./SPEC.md)

---

## Phase 1: 뼈대 — 엔티티 + 리스트/리마인더 CRUD API (인증 없이)

### 1-1. 의존성 + 설정
- [x] `build.gradle.kts`에 `spring-boot-starter-validation` 의존성 추가
- [x] `application.yml`에 `spring.jpa.open-in-view: false` 추가
- [x] ~~`config/JpaAuditingConfig.java`~~ — `@PrePersist`/`@PreUpdate` 콜백 방식 사용 (CLAUDE.md 규칙)

### 1-2. Enum + 엔티티
- [x] `enums/Priority.java` — `NONE, LOW, MEDIUM, HIGH`
- [x] `entity/User.java` — UUID PK, email(unique), password, name, createdAt, updatedAt
- [x] `entity/ReminderList.java` — UUID PK, name, color, icon, isDefault, sortOrder, showCompleted, `@ManyToOne User`
- [x] `entity/Reminder.java` — UUID PK, title, notes, dueDate, dueTime, isCompleted, completedAt, priority, isFlagged, sortOrder, `@ManyToOne ReminderList`, `@ManyToOne User`

### 1-3. Repository
- [x] `repository/UserRepository.java` — `findByEmail`, `existsByEmail`
- [x] `repository/ReminderListRepository.java` — `findByUserIdOrderBySortOrder`
- [x] `repository/ReminderRepository.java` — `findByListId`, 스마트리스트 쿼리(today, scheduled, flagged, completed, all), 검색 쿼리

### 1-4. DTO (Request)
- [x] `dto/request/ReminderCreateRequest.java` — title(필수), notes, dueDate, dueTime, priority, isFlagged, listId
- [x] `dto/request/ReminderUpdateRequest.java` — 모든 필드 옵셔널
- [x] `dto/request/ListCreateRequest.java` — name(필수), color, icon
- [x] `dto/request/ListUpdateRequest.java` — name, color, icon, showCompleted
- [x] `dto/request/ReorderRequest.java` — `List<OrderItem>` (id + sortOrder)

### 1-5. DTO (Response)
- [x] `dto/response/ApiResponse.java` — 공통 래퍼 (data, message)
- [x] `dto/response/ReminderResponse.java` — 리마인더 전체 필드 + listId
- [x] `dto/response/ListResponse.java` — 리스트 전체 필드 + reminderCount
- [x] `dto/response/SmartListCountResponse.java` — today, scheduled, all, flagged, completed 카운트

### 1-6. 예외 처리
- [x] `exception/ResourceNotFoundException.java` — 404
- [x] `exception/DuplicateResourceException.java` — 409
- [x] `exception/UnauthorizedException.java` — 401
- [x] `exception/GlobalExceptionHandler.java` — `@RestControllerAdvice`, 유효성 검증 에러 처리 포함

### 1-7. Service + Controller (리스트)
- [x] `service/ReminderListService.java` — 생성(sortOrder 자동 계산), 전체 조회(카운트 포함), 단건 조회, 수정, 삭제(cascade), 순서변경
- [x] `controller/ReminderListController.java` — `GET /api/lists`, `GET /api/lists/{id}`, `POST /api/lists`, `PUT /api/lists/{id}`, `DELETE /api/lists/{id}`, `PATCH /api/lists/reorder`

### 1-8. Service + Controller (리마인더)
- [x] `service/ReminderService.java` — 생성, 리스트별 조회, 단건 조회, 수정, 삭제, 완료 토글(completedAt 자동), 깃발 토글, 순서변경
- [x] `controller/ReminderController.java` — `GET /api/reminders?listId=`, `GET /api/reminders/{id}`, `POST /api/reminders`, `PUT /api/reminders/{id}`, `DELETE /api/reminders/{id}`, `PATCH /api/reminders/{id}/complete`, `PATCH /api/reminders/{id}/flag`, `PATCH /api/reminders/reorder`

### 1-9. Service + Controller (스마트 리스트 + 검색)
- [x] `service/SmartListService.java` — today(오늘+지연), scheduled(날짜별 그룹핑), all(미완료 전체), flagged, completed, counts 집계
- [x] `controller/SmartListController.java` — `GET /api/smart-lists/today`, `scheduled`, `all`, `flagged`, `completed`, `counts`
- [x] `controller/SearchController.java` — `GET /api/search?q=` (제목+메모 검색, 리스트별 그룹핑)

### 1-10. 초기 데이터 + 빌드 검증
- [x] `config/DataInitializer.java` — 테스트 유저 + "나의 리마인더" 기본 리스트 자동 생성
- [x] `./gradlew build` 성공 확인
- [x] `./gradlew bootRun` 후 curl로 리스트 CRUD 동작 확인
- [x] curl로 리마인더 CRUD + 완료/깃발 토글 확인
- [x] curl로 스마트 리스트 5종 + 검색 확인

---

## Phase 2: 인증 — JWT 로그인/회원가입

### 2-1. 의존성 + 설정
- [x] `build.gradle.kts`에 `spring-boot-starter-security` 추가
- [x] `build.gradle.kts`에 `jjwt-api`, `jjwt-impl`, `jjwt-jackson` (0.12.6) 추가
- [x] `application.yml`에 JWT secret, access-token-expiration(30분), refresh-token-expiration(7일) 추가

### 2-2. Security 구현
- [x] `security/JwtTokenProvider.java` — Access/Refresh 토큰 생성, 토큰 검증, userId 추출
- [x] `security/JwtAuthenticationFilter.java` — `OncePerRequestFilter`, Authorization 헤더에서 Bearer 토큰 추출 → 인증 객체 설정
- [x] `security/UserPrincipal.java` — `UserDetails` 구현, User 엔티티 래핑, `getId()` 메서드
- [x] `config/SecurityConfig.java` — `SecurityFilterChain` 빈, CORS 허용, CSRF 비활성화, `/api/auth/**` + `/h2-console/**` 공개, 나머지 인증 필요
- [x] `config/WebConfig.java` — CORS 전역 설정 (`http://localhost:3000` 허용)

### 2-3. Auth DTO
- [x] `dto/request/SignUpRequest.java` — email(@Email), password(@Size min=8), name(@NotBlank)
- [x] `dto/request/LoginRequest.java` — email(@NotBlank), password(@NotBlank)
- [x] `dto/response/AuthResponse.java` — accessToken, refreshToken, tokenType("Bearer")
- [x] `dto/response/UserResponse.java` — id, email, name

### 2-4. Auth Service + Controller
- [x] `service/AuthService.java` — signup(BCrypt 해시 + 기본 리스트 자동 생성 + 이메일 중복 검증), login(인증 + JWT 발급), refresh(리프레시 토큰 → 새 액세스 토큰), getCurrentUser
- [x] `controller/AuthController.java` — `POST /api/auth/signup`, `POST /api/auth/login`, `POST /api/auth/refresh`, `POST /api/auth/logout`, `GET /api/auth/me`

### 2-5. 기존 코드 인증 전환
- [x] ReminderListController — 하드코딩 userId → `@AuthenticationPrincipal UserPrincipal` 교체
- [x] ReminderController — 동일 교체
- [x] SmartListController — 동일 교체
- [x] SearchController — 동일 교체
- [x] 각 Service에 데이터 소유권 검증 추가 (본인 리소스만 접근)

### 2-6. DataInitializer 수정 + 검증
- [x] DataInitializer — 테스트 유저 비밀번호 BCrypt 해시 적용
- [x] `./gradlew build` 성공 확인- [x] curl: 회원가입 → 로그인(토큰 받기) → 토큰으로 CRUD 호출 확인
- [x] curl: 토큰 없이 호출 시 401 확인
- [x] curl: Refresh 토큰으로 Access 토큰 갱신 확인

---

## Phase 3: 프론트엔드 기반 — Next.js 초기화 + 인증 UI

### 3-1. 프로젝트 생성 + 의존성
- [x] `npx create-next-app@latest frontend` (TypeScript, Tailwind, App Router)
- [x] `npm install zustand axios date-fns lucide-react`

### 3-2. 스타일 설정
- [x] `styles/globals.css` — CSS 변수(라이트/다크), Apple 폰트 스택, 기본 리셋, 스크롤바
- [x] Tailwind v4 `@theme inline` — Apple 커스텀 색상(systemBlue 등), 폰트 패밀리 확장

### 3-3. API 클라이언트 + 유틸리티
- [x] `lib/api.ts` — Axios 인스턴스, baseURL, JWT 인터셉터(자동 토큰 첨부 + 401시 refresh)
- [x] `lib/auth.ts` — localStorage 토큰 저장/조회/삭제
- [x] `lib/constants.ts` — 12색 프리셋 배열, 아이콘 목록

### 3-4. TypeScript 타입 정의
- [x] `types/auth.ts` — User, LoginRequest, SignUpRequest, AuthResponse
- [x] `types/reminder.ts` — Reminder, ReminderCreateRequest, ReminderUpdateRequest, Priority enum
- [x] `types/list.ts` — ReminderList, ListCreateRequest, ListUpdateRequest, SmartListCounts

### 3-5. Zustand 스토어
- [x] `stores/authStore.ts` — user, tokens, login/signup/logout/refreshToken actions
- [x] `stores/reminderStore.ts` — reminders, fetchReminders/create/update/delete/toggleComplete/toggleFlag actions
- [x] `stores/listStore.ts` — lists, smartListCounts, fetchLists/create/update/delete actions
- [x] `stores/uiStore.ts` — selectedListId, selectedListType, selectedReminderId, detailPanelOpen, searchQuery, theme

### 3-6. 루트 레이아웃 + 페이지
- [x] `app/layout.tsx` — 루트 레이아웃, Apple 폰트, ThemeInitializer (html class 토글)
- [x] `app/page.tsx` — 인증 여부에 따라 `/login` 또는 `/reminders`로 리다이렉트

### 3-7. 로그인 페이지
- [x] `app/login/page.tsx` — 로그인 페이지 래퍼
- [x] `components/auth/LoginForm.tsx` — 이메일+비밀번호 폼, Apple 스타일 카드, 에러 표시, 회원가입 링크

### 3-8. 회원가입 페이지
- [x] `app/signup/page.tsx` — 회원가입 페이지 래퍼
- [x] `components/auth/SignupForm.tsx` — 이름+이메일+비밀번호 폼, Apple 스타일 카드, 에러 표시, 로그인 링크

### 3-9. 검증
- [x] `npm run dev` → localhost:3000 접근 확인
- [x] 회원가입 폼 → 백엔드 API 호출 → 성공 시 `/reminders` 리다이렉트 확인
- [x] 로그인 폼 → JWT 발급 → localStorage 저장 → `/reminders` 리다이렉트 확인
- [x] 미인증 상태에서 `/reminders` 접근 시 `/login`으로 리다이렉트 확인

---

## Phase 4: 메인 레이아웃 — 3-Column + 사이드바

### 4-1. 3-Column 레이아웃
- [x] `app/reminders/layout.tsx` — 인증 가드 + flex 컨테이너 (Sidebar 280px | Main flex-1 | DetailPanel 350px)
- [x] `app/reminders/page.tsx` — 메인 뷰, 로그인 시 리스트/카운트 데이터 fetch
- [x] `components/layout/Sidebar.tsx` — 좌측 사이드바 컨테이너 (스마트리스트 + 구분선 + 내 리스트 + 하단 버튼)
- [x] `components/layout/MainContent.tsx` — 중앙 콘텐츠 영역, 빈 상태 화면 ("리스트를 선택하세요")
- [x] `components/layout/DetailPanel.tsx` — 우측 디테일 패널 (Phase 4에서는 빈 스켈레톤)

### 4-2. 스마트 리스트 카드
- [x] `components/smart-list/SmartListNav.tsx` — 2열 CSS Grid, 5개 카드(오늘/예정/전체/깃발/완료), 각 카드에 색상 원형 아이콘 + 카운트 + 이름
- [x] 스마트 리스트 카운트 API 연동 (`GET /api/smart-lists/counts`)
- [x] 카드 클릭 시 uiStore의 selectedListType 변경

### 4-3. 내 리스트 목록
- [x] `components/list/ListItem.tsx` — 색상 원(12px) + 이름 + 우측 카운트 배지, 선택 시 하이라이트
- [x] 리스트 API 연동 (`GET /api/lists`)
- [x] 리스트 클릭 시 uiStore의 selectedListId 변경

### 4-4. 검색바
- [x] `components/common/SearchBar.tsx` — 사이드바 상단, 돋보기 아이콘 + 둥근 입력, 디바운스(300ms)
- [x] 검색 API 연동 (`GET /api/search?q=`)
- [x] 검색 결과를 메인 콘텐츠 영역에 리스트별 그룹핑 표시

### 4-5. 검증
- [x] 3-column 레이아웃이 화면에 올바르게 렌더링 확인
- [x] 스마트 리스트 5개 카드 표시 + 카운트 숫자 API 연동 확인
- [x] 내 리스트 목록 표시 + 클릭 시 선택 상태 변경 확인
- [x] 검색바 입력 시 검색 결과 표시 확인

---

## Phase 5: 리마인더 목록 — 조회 + 생성 + 완료

### 5-1. 리마인더 목록 표시
- [x] `components/reminder/ReminderList.tsx` — 리마인더 배열 렌더링, 리스트 헤더(이름, 리스트 색상), 빈 상태 화면
- [x] `components/reminder/ReminderItem.tsx` — 원형 체크박스(리스트 색상 테두리) + 제목 + 마감일 배지 + 깃발 아이콘 + ⓘ 버튼
- [x] `components/reminder/PriorityBadge.tsx` — `!`(파랑), `!!`(노랑), `!!!`(빨강) 표시
- [x] 리스트 선택 시 리마인더 API 호출 (`GET /api/reminders?listId=`)
- [x] 스마트 리스트 선택 시 스마트 리스트 API 호출 (`GET /api/smart-lists/*`)

### 5-2. 인라인 리마인더 추가
- [x] `components/reminder/ReminderForm.tsx` — "리마인더 추가" 버튼 → 인라인 텍스트 입력
- [x] Enter 키 → `POST /api/reminders` 호출 → 목록에 추가 → 입력 필드 유지 (연속 생성)
- [x] Escape 키 → 입력 취소, 입력 필드 닫기

### 5-3. 완료 토글
- [x] 체크박스 클릭 → `PATCH /api/reminders/{id}/complete` 호출
- [x] 완료 시 원형 체크박스 리스트 색상으로 채움 + 체크마크 표시
- [x] 완료된 항목 제목에 취소선 + 연한 텍스트 적용

### 5-4. 완료 섹션
- [x] 하단 "완료됨 (N)" 접기/펼치기 토글 영역
- [x] 펼침 시 완료된 리마인더 목록 표시
- [x] 완료 항목 체크 해제 시 미완료로 복원

### 5-5. 검증
- [x] 사용자 리스트 선택 → 해당 리스트 리마인더 목록 정상 표시
- [x] 스마트 리스트(오늘/예정/전체/깃발/완료) 선택 → 필터된 결과 표시
- [x] "리마인더 추가" → 제목 입력 → Enter → 목록에 추가됨 확인
- [x] 연속 입력 (Enter 후 바로 다음 제목 입력) 동작 확인
- [x] 체크박스 클릭 → 완료 처리 → 완료 섹션으로 이동 확인
- [x] 완료 섹션 접기/펼치기 동작 확인

---

## Phase 6: 디테일 패널 — 리마인더 상세 편집

### 6-1. 디테일 패널 편집 폼
- [x] `components/layout/DetailPanel.tsx` — 완전한 편집 폼 구현
- [x] 제목 편집 — 큰 텍스트 입력 (`text-xl font-semibold`)
- [x] 메모 편집 — 멀티라인 textarea, 자동 높이 조절 (`auto-resize`)
- [x] 날짜 편집 — DatePicker 토글 (날짜 선택/해제)
- [x] 시간 편집 — TimePicker (날짜 설정 시에만 활성화)
- [x] 우선순위 편집 — 세그먼트 컨트롤 (없음 / ! / !! / !!!)
- [x] 깃발 편집 — Apple 스타일 토글 스위치
- [x] 리스트 변경 — 드롭다운 (색상 원 + 리스트 이름)
- [x] 삭제 버튼 — 하단 빨간색 "리마인더 삭제" 버튼 + 확인 다이얼로그

### 6-2. 슬라이드-인 애니메이션
- [x] ⓘ 버튼 클릭 → 패널 오른쪽에서 슬라이드-인 (`translateX(100%)` → `translateX(0)`)
- [x] `transition-transform 300ms ease` 적용
- [x] 패널 외부 클릭 또는 닫기 버튼 → 슬라이드-아웃

### 6-3. 자동 저장
- [x] 필드 변경 시 디바운스 500ms 후 `PUT /api/reminders/{id}` 호출
- [x] 저장 중 표시 (옵션)

### 6-4. 날짜/시간 선택기
- [x] `components/common/DatePicker.tsx` — 날짜 입력 래퍼 (input type="date" 기반)

### 6-5. 인라인 제목 편집 (메인 목록)
- [x] ReminderItem에서 제목 클릭 → contentEditable 또는 input으로 전환
- [x] Enter 또는 blur → `PUT /api/reminders/{id}` 호출하여 저장

### 6-6. 검증
- [x] ⓘ 클릭 → 디테일 패널 슬라이드-인 애니메이션 확인
- [x] 제목/메모 수정 → 자동 저장 확인 (새로고침 후에도 유지)
- [x] 날짜/시간 설정/해제 동작 확인
- [x] 우선순위 세그먼트 컨트롤 동작 확인
- [x] 깃발 토글 → 깃발 스마트 리스트에 반영 확인
- [x] 리스트 변경 → 다른 리스트로 이동 확인
- [x] 삭제 → 확인 후 리마인더 제거 확인
- [x] 메인 목록에서 인라인 제목 편집 동작 확인

---

## Phase 7: 리스트 관리 — 생성/수정/삭제 + 테마

### 7-1. 범용 모달
- [x] `components/common/Modal.tsx` — backdrop blur + 어둡게, 중앙 정렬 카드, 닫기 핸들링 (Escape + 외부 클릭)

### 7-2. 리스트 생성/수정 모달
- [x] `components/list/ListForm.tsx` — 모달 형태, 상단 원형 프리뷰(색상+아이콘), 이름 입력, ColorPicker, 취소/완료 버튼
- [x] `components/list/ColorPicker.tsx` — 12색 원형 그리드 (4x3), 선택 시 체크마크 표시
- [x] 사이드바 하단 "리스트 추가" 버튼 → 생성 모달 오픈
- [x] 기존 리스트 클릭(또는 우클릭/편집 버튼) → 수정 모달 오픈 (기존값 채움)
- [x] 생성: `POST /api/lists` 호출 → 사이드바 목록에 추가
- [x] 수정: `PUT /api/lists/{id}` 호출 → 사이드바 반영

### 7-3. 리스트 삭제
- [x] 삭제 확인 다이얼로그 — "이 리스트의 모든 리마인더가 삭제됩니다"
- [x] 확인 시 `DELETE /api/lists/{id}` 호출
- [x] 기본 리스트(`isDefault=true`)는 삭제 버튼 비활성화

### 7-4. 다크/라이트 모드
- [x] `components/common/ThemeToggle.tsx` — 사이드바 하단 토글 아이콘 (☀️/🌙)
- [x] `<html>` 태그에 `class="dark"` 토글
- [x] `prefers-color-scheme` 미디어 쿼리로 시스템 설정 자동 감지 (초기값)
- [x] 선택값 localStorage에 저장/복원
- [x] 모든 컴포넌트에 Tailwind `dark:` 변형 적용 확인

### 7-5. 검증
- [x] "리스트 추가" 클릭 → 모달 오픈 → 이름/색상 선택 → 생성 확인
- [x] 리스트 수정 → 이름/색상 변경 반영 확인
- [x] 리스트 삭제 → 확인 다이얼로그 → 삭제 후 사이드바에서 제거 확인
- [x] 기본 리스트 삭제 시도 시 방지 확인
- [x] 다크/라이트 모드 토글 → 전체 UI 테마 전환 확인
- [x] 새로고침 후에도 테마 유지 확인
- [x] 시스템 테마 변경 시 자동 반영 확인 (수동 설정 없을 때)

---

## 전체 진행률

| Phase | 설명 | 작업 수 | 상태 |
|-------|------|---------|------|
| 1 | 백엔드 CRUD (인증 없이) | 25 | ✅ 완료 |
| 2 | JWT 인증 | 19 | ✅ 완료 |
| 3 | 프론트엔드 초기화 + 인증 UI | 19 | ✅ 완료 |
| 4 | 3-Column 레이아웃 + 사이드바 | 14 | ✅ 완료 |
| 5 | 리마인더 목록 + 생성 + 완료 | 15 | ✅ 완료 |
| 6 | 디테일 패널 | 17 | ✅ 완료 |
| 7 | 리스트 관리 + 테마 | 16 | ✅ 완료 |
| **합계** | | **125** | **✅ 전체 완료** |
