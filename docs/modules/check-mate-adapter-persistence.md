# `check-mate-adapter-persistence` 분석

## 역할과 경계

Domain Repository Port를 Spring Data R2DBC로 구현하는 출력 Adapter다. 도메인과 DB Entity를 Mapper로 분리하며 `check-mate-domain`에 의존한다.

## 주요 구성

| 구성 | 책임 |
|---|---|
| `R2dbcScheduleRepository` | 일정 Port 구현 |
| `R2dbcChecklistRepository` | 체크리스트 Port 구현 |
| Spring Data repositories | 파생 쿼리 실행 |
| Entities | 테이블 매핑 |
| Persistence mappers | Domain ↔ Entity 변환 |

## 주요 흐름

```text
Domain Repository Port
  → Adapter
  → Mapper
  → Spring Data R2DBC Repository
  → MariaDB
```

## 평가

도메인 모델과 저장 Entity를 분리했고 Mapper 단위 테스트도 있다. 하지만 pagination과 batch 조회 조건이 데이터 증가 시 병목 또는 오동작을 만들 가능성이 있다.

## 확인된 문제

1. `skip/take` pagination은 결과 제한이 DB가 아니라 reactive stream에서 수행될 수 있다.
2. 조회 기본 종료 시각이 현재부터 365일 뒤라 이후 일정은 기본 조회에서 누락된다.
3. 만료 배치가 필요한 `endAt < now AND completed = false` 전용 쿼리가 없다.
4. 일정 save의 삼항 연산자는 양쪽이 같은 호출로 불필요하다.
5. `schedule_id` foreign key와 주요 조회 컬럼 index가 없다.
6. Mapper 외에 실제 MariaDB 기반 R2DBC 통합 테스트가 없다.
7. `RepeatType`을 존재하지 않는 독립 타입으로 import한다.

## 권장 작업

- P0: `RepeatType` 참조를 바로잡는다.
- P1: DB 수준 `LIMIT/OFFSET` 또는 keyset pagination을 구현한다.
- P1: 만료 일정 전용 쿼리를 추가한다.
- P2: Flyway migration으로 FK와 index를 관리한다.
- P2: Testcontainers MariaDB 통합 테스트를 추가한다.
