# `check-mate-application` 분석

## 역할과 경계

Domain Port를 조합해 일정·체크리스트 유스케이스를 실행한다. Request/Response DTO, Application Service, 발행 이벤트를 보유하며 `check-mate-domain`에 의존한다.

## 주요 구성

| 구성 | 책임 |
|---|---|
| `ScheduleApplicationService` | 일정 CRUD·완료·이벤트 발행 |
| `ChecklistApplicationService` | 체크리스트 CRUD·토글·이벤트 발행 |
| `ScheduleBatchService` | 만료 일정 일괄 완료 |
| Request/Response DTO | 외부 데이터와 도메인 변환 |
| `ScheduleEvent`, `ChecklistEvent` | 이벤트 종류와 payload |

## 주요 흐름

```text
요청 DTO → 도메인 생성/변경 → Repository 저장
                              → EventPublisher 발행
                              → 응답 DTO 변환
```

## 평가

업무 흐름이 Controller와 저장 구현에서 잘 분리되어 있고 Reactor 파이프라인 및 서비스 테스트가 마련돼 있다. 반면 저장과 이벤트 발행 사이의 일관성, 오류 계약, 입력 검증은 아직 약하다.

## 확인된 문제

1. DB 저장 성공 후 Kafka 발행이 실패할 수 있어 원자성이 없다.
2. 없는 ID 조회·수정은 빈 `Mono`로 끝나며 명시적인 Not Found 의미가 없다.
3. 잘못된 `repeatType`을 오류 없이 `NONE`으로 바꾼다.
4. 없는 ID를 삭제해도 삭제 이벤트가 발행될 수 있다.
5. `Instant.now()`가 직접 사용되어 시간 관련 테스트가 비결정적이다.
6. Batch Service가 최대 10,000개를 읽어 개별 저장하며 만료 전용 쿼리를 쓰지 않는다.

## 권장 작업

- P0: `RepeatType` 컴파일 문제를 해소한다.
- P1: Not Found와 validation 예외를 명시적인 application 오류로 정의한다.
- P1: `Clock`을 주입하고 삭제 전 존재 여부를 검증한다.
- P2: 이벤트가 필수라면 Transactional Outbox를 적용한다.
- P2: batch 전용 Port 또는 조건 update를 추가한다.
