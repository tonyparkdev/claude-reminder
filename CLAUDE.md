# Coding Conventions

## 패키지 구조
- `domain`: 엔티티 클래스 (entity 아님)
- `service.ports.in`: Service 인터페이스
- `service`: Service 구현 클래스 (`Default` 접두사)
- `repository`: JPA Repository
- `controller`: REST Controller
- `dto.request`: 요청 DTO
- `dto.response`: 응답 DTO
- `exception`: 예외 클래스

## Service
- 인터페이스는 `service.ports.in` 패키지에 정의
- 구현 클래스는 `service` 패키지에 `Default` 접두사 (예: `DefaultReminderListService`)
- Mock 테스트 사용 금지, `@SpringBootTest` 통합 테스트로 작성

## 도메인 엔티티
- `@Setter` 사용 금지, 명시적 update 메서드 사용 (예: `updateName()`)
- `@Builder`는 생성자에 적용, 기본값 로직은 생성자 내부에서 처리
- 날짜 관리는 `@PrePersist`/`@PreUpdate` 콜백 방식 (`@EnableJpaAuditing` 사용 안 함)

## 테스트
- 기능 추가/수정 시 반드시 검증 테스트를 함께 작성
- 도메인 엔티티 테스트는 순수 단위 테스트 (JPA, Spring Context 의존 금지)
- Service 테스트는 `@SpringBootTest` + `@Transactional` 통합 테스트

## 참고 문서
- SPEC.md: 기능 명세
- PLAN.md: 개발 계획 (7 phases)
- TASKS.md: 구현 태스크 체크리스트
