# 📋 Apple Reminders Web Clone - PRD (Product Requirements Document)

> **프로젝트명:** Claude Reminder
> **버전:** 1.0
> **작성일:** 2026-03-14
> **기술 스택:** Spring Boot 4.0.3 (Backend) + Next.js Latest (Frontend) + H2 Database

---

## 1. 프로젝트 개요

### 1.1 목적
Apple Reminders 앱의 핵심 기능을 웹 브라우저에서 사용할 수 있는 풀스택 웹 애플리케이션을 개발한다.

### 1.2 목표
- Apple Reminders의 핵심 UI/UX를 재현한 웹 애플리케이션
- Spring Boot REST API 기반의 안정적인 백엔드 서비스
- Next.js 기반의 반응형 프론트엔드
- JWT 기반 사용자 인증/인가 시스템

### 1.3 기술 스택

| 구분 | 기술 |
|------|------|
| **Backend** | Spring Boot 4.0.3, Spring Data JPA, Spring Security |
| **Database** | H2 (개발용 인메모리) |
| **인증** | JWT (JSON Web Token) |
| **Frontend** | Next.js (Latest), TypeScript, Tailwind CSS |
| **상태관리** | Zustand |
| **날짜처리** | date-fns |
| **HTTP** | Axios 또는 Fetch API |

### 1.4 개발 전략
MVP(Minimum Viable Product)를 우선 완성한 후, 단계적으로 기능을 확장한다.

---

## 2. MVP 범위 정의

### 2.1 MVP에 포함되는 기능

| 기능 | 설명 |
|------|------|
| ✅ 사용자 인증 | 회원가입, 로그인, JWT 인증 |
| ✅ 리마인더 CRUD | 생성, 조회, 수정, 삭제, 완료 토글 |
| ✅ 리마인더 속성 | 제목, 메모, 마감일/시간, 우선순위, 깃발 |
| ✅ 리스트 관리 | 리스트 CRUD, 색상/아이콘 지정 |
| ✅ 스마트 리스트 | 오늘, 예정, 전체, 깃발 표시, 완료됨 (5개 기본 제공) |
| ✅ 3-Column 레이아웃 | 사이드바 + 메인 콘텐츠 + 디테일 패널 |
| ✅ 인라인 편집 | 리마인더 제목 클릭 시 즉시 편집 |
| ✅ 검색 | 전체 리마인더 검색 (제목, 메모) |
| ✅ 다크/라이트 모드 | 테마 토글 지원 |

### 2.2 Post-MVP (향후 확장)

| 기능 | 우선순위 | 설명 |
|------|----------|------|
| 서브태스크 | 높음 | 리마인더 하위 자식 항목 (자기참조) |
| 태그 시스템 | 높음 | #해시태그 생성, M:N 관계, 필터링 |
| 섹션 | 높음 | 리스트 내 리마인더 그룹화 구분선 |
| 그룹 (폴더) | 보통 | 여러 리스트를 묶는 폴더 |
| 드래그앤드롭 | 보통 | 리마인더 정렬, 리스트 간 이동 |
| 키보드 단축키 | 보통 | ⌘+N, Tab, Shift+Tab 등 |
| 반복 리마인더 | 보통 | 매일/매주/매월 등 반복 설정 |
| 사전 알림 | 낮음 | 브라우저 Notification API |
| 이미지 첨부 | 낮음 | 리마인더에 이미지 업로드 |
| 커스텀 스마트 리스트 | 낮음 | 사용자 정의 필터 조건 |
| 벌크 작업 | 낮음 | 다중 선택 → 일괄 처리 |
| Undo/Redo | 낮음 | 실행 취소/재실행 |
| 반응형 모바일 | 낮음 | 모바일 최적화 레이아웃 |

---

## 3. MVP 기능 상세

### 3.1 사용자 인증

#### 3.1.1 회원가입
- 이메일 + 비밀번호 기반 회원가입
- 필수 입력: 이메일, 비밀번호, 이름
- 비밀번호 최소 8자, 영문+숫자 조합
- 이메일 중복 검증

#### 3.1.2 로그인 / 로그아웃
- 이메일 + 비밀번호 로그인
- JWT Access Token + Refresh Token 발급
- Access Token: 30분 유효
- Refresh Token: 7일 유효
- 로그아웃 시 토큰 무효화

#### 3.1.3 인증 흐름
```
[로그인] → JWT 발급 → Authorization Header (Bearer Token)
→ 만료 시 Refresh Token으로 갱신 → 실패 시 재로그인
```

---

### 3.2 리마인더 (Reminder)

#### 3.2.1 MVP 리마인더 속성

| 속성 | 타입 | 필수 | 설명 |
|------|------|------|------|
| title | String | ✅ | 리마인더 제목 (인라인 편집 가능) |
| notes | Text | - | 추가 메모 (멀티라인) |
| dueDate | Date | - | 마감 날짜 |
| dueTime | Time | - | 마감 시간 (날짜와 함께 사용) |
| isCompleted | Boolean | ✅ | 완료 여부 (기본값: false) |
| completedAt | DateTime | - | 완료 시각 (자동 설정) |
| priority | Enum | ✅ | NONE / LOW / MEDIUM / HIGH |
| isFlagged | Boolean | ✅ | 깃발 표시 (기본값: false) |
| sortOrder | Integer | ✅ | 수동 정렬 순서 |
| list | FK(List) | ✅ | 소속 리스트 |

#### 3.2.2 리마인더 CRUD
- **생성:** "+" 버튼 또는 리스트 상단 인라인 입력. Enter로 연속 생성 가능
- **조회:** 리스트별, 스마트 리스트별 조회
- **수정:** 인라인 제목 편집 + 디테일 패널에서 전체 속성 수정
- **삭제:** 삭제 버튼 클릭. 확인 후 삭제
- **완료:** 체크박스 클릭 → 완료 처리 (completedAt 자동 기록)
- **복원:** 완료 항목에서 체크 해제 시 미완료로 복원

#### 3.2.3 우선순위

| 레벨 | 표시 | 설명 |
|------|------|------|
| NONE | - | 기본값 |
| LOW | `!` | 낮음 (파란색) |
| MEDIUM | `!!` | 보통 (노란색) |
| HIGH | `!!!` | 높음 (빨간색) |

#### 3.2.4 깃발 (Flag)
- 토글 방식의 깃발 표시
- 깃발 설정된 리마인더는 "깃발 표시" 스마트 리스트에 자동 노출
- 주황색 깃발 아이콘으로 표시

---

### 3.3 리스트 (List)

#### 3.3.1 MVP 리스트 속성

| 속성 | 타입 | 필수 | 설명 |
|------|------|------|------|
| name | String | ✅ | 리스트 이름 |
| color | String | ✅ | 색상 (12 프리셋 컬러) |
| icon | String | ✅ | 아이콘 식별자 |
| isDefault | Boolean | ✅ | 기본 리스트 여부 (최초 1개) |
| sortOrder | Integer | ✅ | 사이드바 정렬 순서 |
| showCompleted | Boolean | ✅ | 완료 항목 표시 여부 |

#### 3.3.2 리스트 관리
- **생성:** 사이드바 하단 "리스트 추가" 버튼 → 이름, 색상, 아이콘 선택 모달
- **수정:** 리스트 이름/색상/아이콘 변경
- **삭제:** 확인 다이얼로그 ("이 리스트의 모든 리마인더가 삭제됩니다")
- **기본 리스트:** 회원가입 시 "나의 리마인더" 리스트 자동 생성

#### 3.3.3 리스트 색상 프리셋 (12색)
빨강, 주황, 노랑, 초록, 청록, 파랑, 남색, 보라, 분홍, 갈색, 회색, 검정

---

### 3.4 스마트 리스트 (Smart List)

MVP에서는 5개의 기본 제공 스마트 리스트만 구현한다. (사용자 정의 스마트 리스트는 Post-MVP)

| 스마트 리스트 | 아이콘 | 필터 조건 |
|--------------|--------|----------|
| **오늘** | 📅 | dueDate = 오늘 OR dueDate < 오늘 (지연됨) |
| **예정** | 📆 | dueDate IS NOT NULL. 날짜별 그룹핑 |
| **전체** | 📋 | 모든 미완료 리마인더 |
| **깃발 표시** | 🚩 | isFlagged = true |
| **완료됨** | ✅ | isCompleted = true |

각 스마트 리스트에는 해당 조건의 리마인더 **카운트 배지**를 표시한다.

---

### 3.5 검색

- 사이드바 상단 검색바
- 전체 리마인더 대상 검색 (제목, 메모)
- 실시간 필터링 (타이핑 시 즉시 결과 갱신)
- 검색 결과는 리스트별로 그룹핑하여 표시

---

## 4. MVP UI/UX 설계

### 4.1 전체 레이아웃 (3-Column, Desktop)

```
┌──────────────────────────────────────────────────────────────────┐
│  ┌─────────────┐  ┌─────────────────────────┐  ┌─────────────┐  │
│  │   SIDEBAR    │  │      MAIN CONTENT       │  │   DETAIL    │  │
│  │  (280px)     │  │     (flex-grow)          │  │   PANEL     │  │
│  │             │  │                         │  │  (350px)    │  │
│  │ 🔍 검색     │  │  📋 리스트 이름          │  │             │  │
│  │             │  │  [+ 리마인더 추가]       │  │  제목       │  │
│  │ 스마트 리스트 │  │                         │  │  메모       │  │
│  │  📅 오늘  3 │  │  ○ 리마인더 1       ⓘ  │  │  날짜/시간  │  │
│  │  📆 예정  5 │  │  ○ 리마인더 2       ⓘ  │  │  우선순위   │  │
│  │  📋 전체 12 │  │  ○ 리마인더 3       ⓘ  │  │  깃발       │  │
│  │  🚩 깃발  2 │  │                         │  │  리스트     │  │
│  │  ✅ 완료  8 │  │  ── 완료됨 (3) ──       │  │             │  │
│  │             │  │  ● 완료된 항목 1        │  │  [삭제]     │  │
│  │ 내 리스트    │  │  ● 완료된 항목 2        │  │             │  │
│  │  🔴 개인  4 │  │                         │  │             │  │
│  │  🔵 업무  6 │  │                         │  │             │  │
│  │  🟢 쇼핑  2 │  │                         │  │             │  │
│  │             │  │                         │  │             │  │
│  │ [+ 리스트]  │  │                         │  │             │  │
│  └─────────────┘  └─────────────────────────┘  └─────────────┘  │
└──────────────────────────────────────────────────────────────────┘
```

### 4.2 사이드바 (Sidebar)

- **검색바:** 최상단, 전체 리마인더 검색
- **스마트 리스트:** 고정 영역. 각 항목에 카운트 배지 표시
- **내 리스트:** 사용자 생성 리스트. 색상 원 + 이름 + 카운트
- **리스트 추가 버튼:** 하단 고정

### 4.3 메인 콘텐츠 영역

- **리스트 헤더:** 리스트 이름 (리스트 색상 적용)
- **리마인더 추가:** 상단 "+" 버튼 → 인라인 텍스트 입력, Enter로 생성
- **리마인더 행:** 체크박스(원형) | 우선순위 표시 | 제목 | 마감일 배지 | 깃발 아이콘 | ⓘ 버튼
- **완료 섹션:** 하단 접기/펼치기 가능 영역에 완료 항목 표시 (showCompleted 토글)
- **빈 상태:** "리마인더 없음" 안내 문구

### 4.4 디테일 패널 (Inspector)

- 리마인더의 ⓘ 버튼 클릭 시 오른쪽에서 슬라이드-인
- 편집 가능 필드:
  - **제목:** 텍스트 입력
  - **메모:** 멀티라인 텍스트 영역
  - **날짜:** 캘린더 위젯 (날짜 선택)
  - **시간:** 타임피커
  - **우선순위:** 세그먼트 컨트롤 (없음/낮음/보통/높음)
  - **깃발:** 토글 스위치
  - **리스트:** 드롭다운으로 다른 리스트로 이동
- **삭제 버튼:** 하단

### 4.5 다크/라이트 모드

- 시스템 설정 자동 감지 (`prefers-color-scheme`)
- 수동 토글 지원 (사이드바 하단 또는 헤더)
- CSS 변수(Custom Properties)로 테마 구현

### 4.6 인증 페이지

- **로그인 페이지:** 이메일 + 비밀번호 입력 폼, 회원가입 링크
- **회원가입 페이지:** 이름 + 이메일 + 비밀번호 입력 폼, 로그인 링크
- 미인증 시 로그인 페이지로 리다이렉트

---

## 5. MVP 데이터 모델

### 5.1 ERD

```
User (1) ──────< (N) List
List (1) ──────< (N) Reminder
```

> Post-MVP에서 추가될 관계:
> - Group (1) ──< (N) List
> - Section (1) ──< (N) Reminder
> - Reminder (1) ──< (N) Reminder (subtasks)
> - Reminder (N) ──>< (N) Tag (M:N)
> - Reminder (1) ──< (N) Attachment

### 5.2 엔티티 정의

#### User
```
id              UUID (PK)
email           String (UNIQUE, NOT NULL)
password        String (NOT NULL, BCrypt 해시)
name            String (NOT NULL)
createdAt       LocalDateTime
updatedAt       LocalDateTime
```

#### ReminderList
```
id              UUID (PK)
name            String (NOT NULL)
color           String (NOT NULL, default: "BLUE")
icon            String (NOT NULL, default: "list")
isDefault       Boolean (default: false)
sortOrder       Integer (NOT NULL)
showCompleted   Boolean (default: false)
createdAt       LocalDateTime
updatedAt       LocalDateTime

userId          FK → User (NOT NULL)
```

#### Reminder
```
id              UUID (PK)
title           String (NOT NULL)
notes           Text (nullable)
dueDate         LocalDate (nullable)
dueTime         LocalTime (nullable)
isCompleted     Boolean (default: false)
completedAt     LocalDateTime (nullable)
priority        Enum(NONE, LOW, MEDIUM, HIGH) (default: NONE)
isFlagged       Boolean (default: false)
sortOrder       Integer (NOT NULL)
createdAt       LocalDateTime
updatedAt       LocalDateTime

listId          FK → ReminderList (NOT NULL)
userId          FK → User (NOT NULL)
```

> **확장 대비 필드 (Post-MVP에서 활성화):**
> - url: String (nullable)
> - sectionId: FK → Section (nullable)
> - parentId: FK → Reminder (nullable, self-ref)
> - earlyReminder: Enum (nullable)
> - recurrence: JSON (nullable)

---

## 6. MVP API 설계

### 6.1 인증 API

| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | `/api/auth/signup` | 회원가입 |
| POST | `/api/auth/login` | 로그인 (JWT 발급) |
| POST | `/api/auth/refresh` | Access Token 갱신 |
| POST | `/api/auth/logout` | 로그아웃 |
| GET | `/api/auth/me` | 현재 사용자 정보 |

#### 요청/응답 예시

**POST /api/auth/signup**
```json
// Request
{ "email": "user@example.com", "password": "password123", "name": "홍길동" }

// Response (201)
{ "id": "uuid", "email": "user@example.com", "name": "홍길동" }
```

**POST /api/auth/login**
```json
// Request
{ "email": "user@example.com", "password": "password123" }

// Response (200)
{ "accessToken": "eyJhbG...", "refreshToken": "eyJhbG...", "tokenType": "Bearer" }
```

### 6.2 리마인더 API

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/api/reminders?listId={id}` | 리스트별 리마인더 조회 |
| GET | `/api/reminders/{id}` | 리마인더 상세 조회 |
| POST | `/api/reminders` | 리마인더 생성 |
| PUT | `/api/reminders/{id}` | 리마인더 수정 |
| PATCH | `/api/reminders/{id}/complete` | 완료 토글 |
| PATCH | `/api/reminders/{id}/flag` | 깃발 토글 |
| DELETE | `/api/reminders/{id}` | 리마인더 삭제 |
| PATCH | `/api/reminders/reorder` | 순서 변경 (벌크) |

#### 요청/응답 예시

**POST /api/reminders**
```json
// Request
{
  "title": "우유 사기",
  "notes": "저지방 우유",
  "dueDate": "2026-03-15",
  "dueTime": "18:00",
  "priority": "MEDIUM",
  "isFlagged": false,
  "listId": "uuid"
}

// Response (201)
{
  "id": "uuid",
  "title": "우유 사기",
  "notes": "저지방 우유",
  "dueDate": "2026-03-15",
  "dueTime": "18:00",
  "isCompleted": false,
  "completedAt": null,
  "priority": "MEDIUM",
  "isFlagged": false,
  "sortOrder": 0,
  "listId": "uuid",
  "createdAt": "2026-03-14T10:30:00",
  "updatedAt": "2026-03-14T10:30:00"
}
```

### 6.3 리스트 API

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/api/lists` | 전체 리스트 조회 (카운트 포함) |
| GET | `/api/lists/{id}` | 리스트 상세 (리마인더 포함) |
| POST | `/api/lists` | 리스트 생성 |
| PUT | `/api/lists/{id}` | 리스트 수정 |
| DELETE | `/api/lists/{id}` | 리스트 삭제 (리마인더 함께 삭제) |
| PATCH | `/api/lists/reorder` | 리스트 순서 변경 |

### 6.4 스마트 리스트 API

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/api/smart-lists/today` | 오늘 + 지연된 리마인더 |
| GET | `/api/smart-lists/scheduled` | 예정된 리마인더 (날짜 그룹핑) |
| GET | `/api/smart-lists/all` | 전체 미완료 리마인더 |
| GET | `/api/smart-lists/flagged` | 깃발 표시 리마인더 |
| GET | `/api/smart-lists/completed` | 완료된 리마인더 |
| GET | `/api/smart-lists/counts` | 모든 스마트 리스트 카운트 (사이드바용) |

### 6.5 검색 API

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/api/search?q={query}` | 리마인더 검색 (제목, 메모) |

### 6.6 공통 응답 형식

**성공 응답:**
```json
{
  "data": { ... },
  "message": "success"
}
```

**에러 응답:**
```json
{
  "error": {
    "code": "NOT_FOUND",
    "message": "리마인더를 찾을 수 없습니다."
  }
}
```

**에러 코드:**

| HTTP Status | 코드 | 설명 |
|-------------|------|------|
| 400 | VALIDATION_ERROR | 입력값 유효성 검증 실패 |
| 401 | UNAUTHORIZED | 인증 필요 |
| 403 | FORBIDDEN | 권한 없음 |
| 404 | NOT_FOUND | 리소스 없음 |
| 409 | DUPLICATE | 중복 리소스 |
| 500 | INTERNAL_ERROR | 서버 내부 오류 |

---

## 7. MVP 프로젝트 구조

### 7.1 백엔드 (Spring Boot)

```
src/main/java/tony/ai/claudereminder/
├── config/
│   ├── SecurityConfig.java          # Spring Security + CORS 설정
│   └── WebConfig.java               # 웹 설정
├── security/
│   ├── JwtTokenProvider.java        # JWT 생성/검증
│   ├── JwtAuthenticationFilter.java # 요청 필터
│   └── UserPrincipal.java           # 인증 사용자 정보
├── entity/
│   ├── User.java
│   ├── Reminder.java
│   └── ReminderList.java
├── enums/
│   └── Priority.java                # NONE, LOW, MEDIUM, HIGH
├── repository/
│   ├── UserRepository.java
│   ├── ReminderRepository.java
│   └── ReminderListRepository.java
├── service/
│   ├── AuthService.java
│   ├── ReminderService.java
│   ├── ReminderListService.java
│   └── SmartListService.java
├── controller/
│   ├── AuthController.java
│   ├── ReminderController.java
│   ├── ReminderListController.java
│   ├── SmartListController.java
│   └── SearchController.java
├── dto/
│   ├── request/
│   │   ├── SignUpRequest.java
│   │   ├── LoginRequest.java
│   │   ├── ReminderCreateRequest.java
│   │   ├── ReminderUpdateRequest.java
│   │   ├── ListCreateRequest.java
│   │   └── ReorderRequest.java
│   └── response/
│       ├── AuthResponse.java
│       ├── UserResponse.java
│       ├── ReminderResponse.java
│       ├── ListResponse.java
│       ├── SmartListCountResponse.java
│       └── ApiResponse.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── ResourceNotFoundException.java
│   ├── DuplicateResourceException.java
│   └── UnauthorizedException.java
└── ClaudereminderApplication.java
```

### 7.2 프론트엔드 (Next.js)

```
frontend/
├── app/
│   ├── layout.tsx                   # 루트 레이아웃 + 폰트 + 테마
│   ├── page.tsx                     # 랜딩 → /login 또는 /reminders 리다이렉트
│   ├── login/
│   │   └── page.tsx                 # 로그인 페이지
│   ├── signup/
│   │   └── page.tsx                 # 회원가입 페이지
│   └── reminders/
│       ├── layout.tsx               # 3-Column 레이아웃 (인증 필수)
│       └── page.tsx                 # 메인 리마인더 뷰
├── components/
│   ├── layout/
│   │   ├── Sidebar.tsx              # 사이드바 (스마트리스트 + 내 리스트)
│   │   ├── MainContent.tsx          # 메인 콘텐츠 (리마인더 목록)
│   │   └── DetailPanel.tsx          # 디테일 패널 (리마인더 편집)
│   ├── reminder/
│   │   ├── ReminderItem.tsx         # 리마인더 행 (체크박스 + 제목 + 배지)
│   │   ├── ReminderList.tsx         # 리마인더 목록
│   │   ├── ReminderForm.tsx         # 인라인 리마인더 추가 폼
│   │   └── PriorityBadge.tsx        # 우선순위 표시 (!,!!,!!!)
│   ├── list/
│   │   ├── ListItem.tsx             # 사이드바 리스트 항목
│   │   ├── ListForm.tsx             # 리스트 생성/수정 모달
│   │   └── ColorPicker.tsx          # 색상 선택기
│   ├── smart-list/
│   │   └── SmartListNav.tsx         # 스마트 리스트 네비게이션
│   ├── common/
│   │   ├── SearchBar.tsx            # 검색바
│   │   ├── DatePicker.tsx           # 날짜 선택기
│   │   ├── Modal.tsx                # 범용 모달
│   │   └── ThemeToggle.tsx          # 다크/라이트 모드 토글
│   └── auth/
│       ├── LoginForm.tsx            # 로그인 폼
│       └── SignupForm.tsx           # 회원가입 폼
├── stores/
│   ├── authStore.ts                 # 인증 상태 (Zustand)
│   ├── reminderStore.ts             # 리마인더 상태
│   ├── listStore.ts                 # 리스트 상태
│   └── uiStore.ts                   # UI 상태 (선택된 리스트, 디테일 패널 등)
├── hooks/
│   ├── useAuth.ts                   # 인증 관련 훅
│   ├── useReminders.ts              # 리마인더 CRUD 훅
│   ├── useLists.ts                  # 리스트 CRUD 훅
│   └── useTheme.ts                  # 테마 관련 훅
├── lib/
│   ├── api.ts                       # Axios 인스턴스 + JWT 인터셉터
│   ├── auth.ts                      # 토큰 저장/조회/삭제 유틸
│   └── constants.ts                 # 색상 프리셋, 아이콘 목록
├── types/
│   ├── reminder.ts                  # Reminder 타입 정의
│   ├── list.ts                      # List 타입 정의
│   └── auth.ts                      # Auth 관련 타입 정의
├── styles/
│   └── globals.css                  # 글로벌 CSS + CSS 변수 (테마)
├── next.config.ts
├── tailwind.config.ts
├── tsconfig.json
└── package.json
```

---

## 8. 비기능적 요구사항

### 8.1 성능
- API 응답 시간: 200ms 이내
- 페이지 초기 로딩: 2초 이내 (LCP)
- 리마인더 최대 500개까지 원활한 동작

### 8.2 보안
- 비밀번호 BCrypt 해시 저장
- JWT 토큰 기반 인증
- CORS 설정 (프론트엔드 도메인만 허용)
- SQL Injection 방지 (JPA Parameterized Query)
- XSS 방지 (입력값 이스케이프)

### 8.3 브라우저 지원
- Chrome 최신 2개 버전
- Firefox 최신 2개 버전
- Safari 최신 2개 버전
- Edge 최신 2개 버전

---

## 9. MVP 개발 단계

### Phase 1: 프로젝트 기반 + 인증 (백엔드)
- [ ] 백엔드 패키지 구조 생성 (config, entity, repository, service, controller, dto, exception)
- [ ] Spring Security + JWT 설정
- [ ] User 엔티티 + UserRepository
- [ ] AuthService + AuthController (signup, login, refresh, logout, me)
- [ ] GlobalExceptionHandler + 커스텀 예외 클래스
- [ ] CORS 설정

### Phase 2: 핵심 CRUD API (백엔드)
- [ ] ReminderList 엔티티 + Repository + Service + Controller
- [ ] Reminder 엔티티 + Repository + Service + Controller
- [ ] SmartListService + SmartListController (today, scheduled, all, flagged, completed)
- [ ] SearchController (제목, 메모 검색)
- [ ] 리마인더 완료 토글 / 깃발 토글 API
- [ ] 리마인더/리스트 순서 변경 API
- [ ] 회원가입 시 기본 리스트 자동 생성

### Phase 3: 프론트엔드 초기화 + 인증 (프론트엔드)
- [ ] Next.js 프로젝트 생성 (TypeScript, Tailwind CSS)
- [ ] Axios 인스턴스 + JWT 인터셉터 설정
- [ ] Zustand 스토어 설정 (auth, reminder, list, ui)
- [ ] 로그인 페이지 + 폼
- [ ] 회원가입 페이지 + 폼
- [ ] 인증 미들웨어 (미인증 시 리다이렉트)

### Phase 4: 핵심 UI 구현 (프론트엔드)
- [ ] 3-Column 레이아웃 (Sidebar + MainContent + DetailPanel)
- [ ] 사이드바: 스마트 리스트 + 내 리스트 + 카운트 배지
- [ ] 메인 콘텐츠: 리마인더 목록 표시
- [ ] 리마인더 추가 (인라인 입력)
- [ ] 리마인더 완료 토글 (체크박스)
- [ ] 디테일 패널: 리마인더 속성 편집
- [ ] 리스트 생성/수정/삭제 모달
- [ ] 검색바 + 실시간 검색 결과
- [ ] 다크/라이트 모드 토글
- [ ] 빈 상태 화면

---

## 10. Post-MVP 로드맵

### Post-MVP Phase 1: 구조 확장 (높음)
- [ ] 서브태스크 (Reminder 자기참조 관계, parentId)
- [ ] 태그 시스템 (Tag 엔티티, M:N 조인 테이블, 태그 필터링)
- [ ] 섹션 (Section 엔티티, 리스트 내 그룹화)
- [ ] 그룹/폴더 (Group 엔티티, 리스트 묶기)
- [ ] URL 필드 추가

### Post-MVP Phase 2: UX 강화 (보통)
- [ ] 드래그앤드롭 (@dnd-kit: 리마인더 정렬, 리스트 간 이동, 서브태스크 만들기)
- [ ] 키보드 단축키 (⌘+N, Enter, Tab, Shift+Tab, ⌘+Z, Escape, ↑/↓, Space)
- [ ] 체크박스 완료 애니메이션 (리스트 색상 채움 + 페이드아웃)
- [ ] 반응형 디자인 (Tablet 2-column, Mobile 1-column)
- [ ] 컨텍스트 메뉴 (우클릭 메뉴)
- [ ] Undo/Redo

### Post-MVP Phase 3: 고급 기능 (낮음)
- [ ] 반복 리마인더 (recurrence JSON, 프리셋 + 커스텀)
- [ ] 사전 알림 (earlyReminder, 브라우저 Notification API)
- [ ] 이미지 첨부파일 (Attachment 엔티티, 파일 업로드/다운로드)
- [ ] 커스텀 스마트 리스트 (사용자 정의 필터 조합)
- [ ] 벌크 작업 (다중 선택 → 일괄 완료/삭제/이동/깃발)
- [ ] 정렬 옵션 (마감일/생성일/우선순위/제목별 정렬)

---

## 11. 용어 정의

| 용어 | 정의 |
|------|------|
| **리마인더 (Reminder)** | 할 일 항목. 제목, 메모, 마감일 등의 속성을 가짐 |
| **리스트 (List)** | 리마인더를 담는 컨테이너. 색상과 아이콘을 가짐 |
| **스마트 리스트 (Smart List)** | 필터 조건으로 자동 생성되는 동적 리마인더 뷰 |
| **깃발 (Flag)** | 리마인더에 표시하는 중요 마커 |
| **디테일 패널 (Detail Panel)** | 리마인더의 모든 속성을 편집하는 우측 패널 |
| **서브태스크 (Subtask)** | *[Post-MVP]* 리마인더의 하위 항목 |
| **섹션 (Section)** | *[Post-MVP]* 리스트 내에서 리마인더를 그룹화하는 구분선 |
| **그룹 (Group)** | *[Post-MVP]* 여러 리스트를 묶는 폴더 |
| **태그 (Tag)** | *[Post-MVP]* 리마인더에 부여하는 라벨 (#해시태그) |
