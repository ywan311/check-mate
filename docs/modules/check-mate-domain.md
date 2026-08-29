# `check-mate-domain` 분석

## 역할과 경계

가장 안쪽의 핵심 모듈이다. `Schedule`, `Checklist` 모델과 `ScheduleRepository`, `ChecklistRepository`, `EventPublisher` Port를 제공한다. 다른 프로젝트 모듈에는 의존하지 않으며 Lombok만 컴파일 시 사용한다.

## 주요 구성

| 구성 | 책임 |
|---|---|
| `Schedule` | 일정 상태와 완료 상태 변경 |
| `Checklist` | 체크 항목 상태와 토글 |
| `ScheduleRepository` | 일정 저장·조회·삭제 Port |
| `ChecklistRepository` | 체크리스트 저장·조회·삭제 Port |
| `DomainEvent` | 이벤트 공통 계약 |
| `EventPublisher` | 이벤트 발행 Port |

상태 변경은 setter 대신 새 인스턴스를 반환한다. `Schedule.complete()`와 `Checklist.toggleChecked()`가 대표적인 도메인 연산이다.

## 의존 방향

```text
application ────────┐
persistence ────────┼─→ domain
kafka adapters ─────┘
```

## 평가

도메인과 저장 기술을 분리했고 핵심 변경 로직의 단위 테스트도 있다. 다만 Builder만으로 유효하지 않은 객체를 만들 수 있고, Port가 Reactor 타입에 의존해 완전한 라이브러리 독립성은 갖지 않는다.

## 확인된 문제

1. `RepeatType`은 `Schedule` 내부 enum이지만 application과 persistence는 독립 클래스처럼 import한다. 현재 소스 기준 컴파일 차단 가능성이 높다.
2. `Schedule.complete()`는 기존 `updatedAt`이 있으면 변경 시각을 갱신하지 않는다.
3. 빈 제목, 종료가 시작보다 이른 일정, 음수 정렬 순서 등의 불변식 검증이 없다.
4. `scheduleId`만으로 연결해 관련 일정의 존재를 도메인에서 보장하지 않는다.

## 권장 작업

- P0: `RepeatType`을 독립 enum으로 분리하거나 모든 참조를 `Schedule.RepeatType`으로 통일한다.
- P0: 완료·토글 시각을 `Clock` 기반으로 일관되게 갱신한다.
- P1: 생성 팩터리와 명시적 validation으로 도메인 불변식을 보호한다.
- P2: Reactor가 도메인 Port에 포함되는 선택을 아키텍처 원칙으로 기록한다.
