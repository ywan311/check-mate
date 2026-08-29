# Check Mate 모듈 분석

> 분석 기준: 현재 `settings.gradle`, 각 모듈의 `build.gradle`, `src/main`, `src/test` 정적 검토
> 분석일: 2026-08-29

## 1. 전체 구조

Check Mate는 헥사고날 아키텍처를 지향하는 Java 21 / Spring Boot 3.3.5 멀티 모듈 프로젝트다. 핵심 모델과 Port를 안쪽에 두고, Web·R2DBC·Kafka를 바깥쪽 Adapter로 분리한다. 실행 가능한 애플리케이션은 API 서버와 Kafka consumer 두 개다.

```text
check-mate-domain
       ↑
check-mate-application
   ↑        ↑         ↑
 web   persistence   kafka-producer
   \        |        /
        batch
          ↑
     check-mate-app

check-mate-domain
       ↑
kafka-consumer
       ↑
check-mate-event-consumer-app
```

Gradle에 선언된 직접 의존성은 다음과 같다.

| 모듈 | 직접 프로젝트 의존성 | 역할 |
|---|---|---|
| `check-mate-domain` | 없음 | 도메인 모델과 Port |
| `check-mate-application` | domain | 유스케이스와 DTO, 이벤트 |
| `check-mate-adapter-web` | application | REST 입력 Adapter |
| `check-mate-adapter-persistence` | domain | R2DBC 출력 Adapter |
| `check-mate-adapter-kafka-producer` | application | Kafka 이벤트 출력 Adapter |
| `check-mate-adapter-kafka-consumer` | domain | Kafka 이벤트 입력 Adapter |
| `check-mate-batch` | application | 만료 일정 처리 Job |
| `check-mate-app` | web, persistence, kafka-producer, batch | API/Batch 실행 조립체 |
| `check-mate-event-consumer-app` | kafka-consumer | Consumer 실행 조립체 |

## 2. `check-mate-domain`

### 책임

- `Schedule`, `Checklist` 도메인 모델 보유
- `ScheduleRepository`, `ChecklistRepository`, `EventPublisher` Port 정의
- Reactor의 `Mono`, `Flux`를 Port 반환 타입으로 사용

### 현재 구현

- 모델은 setter 없이 Builder와 복사 메서드(`complete`, `toggleChecked`, `withId`)로 상태를 변경한다.
- 일정은 반복 유형, 완료 여부, 시작·종료 시각을 가진다.
- 체크리스트는 정렬 순서, 날짜, 연결된 일정 ID를 가진다.

### 좋은 점

- 저장 기술이나 HTTP 타입에 직접 의존하지 않는다.
- 상태 변경 로직이 모델에 있어 Application Service의 단순 조립이 가능하다.
- 핵심 상태 변경에 단위 테스트가 존재한다.

### 문제와 개선점

1. **현재 컴파일을 막는 `RepeatType` 불일치**: `RepeatType`은 `Schedule`의 중첩 enum인데 Application과 Persistence는 `com.yoowkim.checkmate.domain.schedule.RepeatType`이라는 독립 타입을 import한다. 독립 파일로 분리하거나 모든 사용처를 `Schedule.RepeatType`으로 통일해야 한다.
2. `Schedule.complete()`는 `updatedAt`이 이미 있으면 기존 값을 유지한다. 완료 상태가 바뀐 시각을 기록하려면 항상 `Instant.now()` 또는 주입한 Clock을 써야 한다.
3. Builder가 모든 필드를 열어두어 빈 제목, 역전된 시작/종료 시각 같은 잘못된 상태를 만들 수 있다. 생성 팩터리와 명시적 검증이 필요하다.
4. 도메인 Port가 Reactor에 의존한다. 프로젝트 전체가 Reactive라는 선택을 유지한다면 실용적이나, 완전한 프레임워크 독립성을 원하면 경계의 비동기 타입 전략을 별도로 결정해야 한다.
5. 체크리스트의 `scheduleId`는 원시 ID라 일정 존재 여부를 도메인에서 보장하지 않는다.

## 3. `check-mate-application`

### 책임

- 일정·체크리스트 CRUD 유스케이스 실행
- Request/Response DTO와 도메인 간 변환
- 저장 후 도메인 이벤트 발행
- 배치에서 사용할 만료 일정 완료 처리

### 현재 흐름

```text
Controller → ApplicationService → Repository Port → R2DBC Adapter
                              └→ EventPublisher Port → Kafka Adapter
```

### 좋은 점

- Controller와 저장 구현에서 업무 흐름을 분리했다.
- 생성·수정·토글·삭제 이벤트 종류가 명확하다.
- Reactor 기반 파이프라인을 유지하며 서비스 단위 테스트가 있다.

### 문제와 개선점

1. **저장과 Kafka 발행의 원자성이 없다.** DB 저장 성공 후 Kafka가 실패할 수 있으며, producer는 실패를 삼킨다. 중요한 이벤트라면 Transactional Outbox가 필요하다.
2. 조회 결과가 비어도 명시적 Not Found 오류로 바꾸지 않아 Web 계층에서 기대한 404가 보장되지 않는다.
3. Bean Validation이 없고 잘못된 `repeatType`은 오류 대신 조용히 `NONE`으로 바뀐다. 잘못된 입력은 400으로 반환하는 편이 안전하다.
4. Application DTO가 HTTP Adapter와 공유된다. 작은 프로젝트에서는 간단하지만, API 계약이 커지면 Web request 모델과 use-case command를 분리하는 것이 좋다.
5. 삭제 전에 존재 여부를 확인하지 않으므로 없는 ID 삭제에서도 삭제 이벤트가 발행될 수 있다.
6. `ScheduleBatchService`는 한 번에 최대 10,000건을 읽고 개별 저장한다. 규모가 커지면 DB 조건 쿼리와 chunk 처리 또는 bulk update가 필요하다.
7. 시간 생성에 `Instant.now()`가 직접 퍼져 있어 테스트 결정성이 낮다. `Clock` 주입을 고려한다.

## 4. `check-mate-adapter-web`

### 책임

- `/api/schedules`, `/api/checklists` REST API 제공
- 요청 파라미터와 JSON body를 Application DTO로 전달
- Expo 등 별도 origin의 프런트엔드를 위한 CORS 설정

### 제공 API

- Schedule: 목록, 상세, 생성, 수정, 완료 상태 변경, 삭제
- Checklist: 목록, 상세, 생성, 수정, 체크 토글, 삭제

### 좋은 점

- Controller가 얇고 유스케이스 위임에 집중한다.
- 모든 API가 `Mono`/`Flux`를 그대로 반환해 WebFlux 흐름을 유지한다.
- Controller 테스트가 일정과 체크리스트 각각 존재한다.

### 문제와 개선점

1. 요청 DTO에 `@Valid`, `@NotBlank`, 날짜 범위, pagination 범위 검증이 없다. 음수 page/size나 빈 제목을 차단해야 한다.
2. 전역 예외 처리기가 없어 404·400·409 등의 API 오류 계약이 정의되지 않았다.
3. `PUT`이 null 필드를 기존 값으로 유지해 실제 의미는 PATCH에 가깝다. PUT 전체 교체와 PATCH 부분 변경 중 계약을 명확히 해야 한다.
4. `Instant` query parameter의 기대 형식과 오류 응답이 문서화되지 않았다.
5. `allowedOriginPatterns("*")`와 credentials 허용 조합은 개발 편의 설정이다. 운영에서는 명시적인 origin 목록으로 제한해야 한다.
6. OpenAPI 명세가 없어 FE 연동 시 계약을 수작업으로 맞춰야 한다.

## 5. `check-mate-adapter-persistence`

### 책임

- Domain Repository Port의 R2DBC 구현
- Domain ↔ R2DBC Entity 매핑
- 날짜·일정 ID 기반 조회와 애플리케이션 레벨 pagination

### 좋은 점

- 도메인 모델과 DB Entity를 분리했다.
- Mapper를 독립 클래스로 두고 단위 테스트한다.
- Repository Adapter가 Spring Data 세부 구현을 감싼다.

### 문제와 개선점

1. `skip/take` pagination은 DB가 결과 전체를 읽어 전송할 가능성이 있어 데이터가 커질수록 비효율적이다. SQL `LIMIT/OFFSET` 또는 keyset pagination으로 내려야 한다.
2. 기본 `to`가 현재로부터 365일 뒤라 그 이후 일정은 파라미터 없이 조회되지 않는다. 무제한 조회 정책 또는 명시적인 기본 범위를 API 계약으로 정해야 한다.
3. 만료 일정 배치는 `startAt between` 조회를 재사용한다. 요구사항은 `endAt < now AND completed = false`일 가능성이 높으므로 전용 쿼리가 필요하다.
4. `R2dbcScheduleRepository.save()`의 삼항 연산자는 양쪽이 같은 호출이라 불필요하다.
5. `schema.sql`의 `schedule_id`에는 foreign key와 index가 없고, 주요 날짜·정렬 컬럼에도 index가 없다.
6. R2DBC 통합 테스트가 없고 Mapper 테스트만 있다. Testcontainers 기반 MariaDB 테스트를 추가하면 파생 쿼리·스키마·타입 매핑 오류를 잡을 수 있다.

## 6. `check-mate-adapter-kafka-producer`

### 책임

- `EventPublisher` Port 구현
- 도메인 이벤트를 JSON 문자열로 직렬화해 Kafka topic에 발행

### 좋은 점

- Kafka 세부사항이 Application/Domain에서 격리된다.
- topic 이름을 설정으로 외부화했다.
- 직렬화와 전송 동작의 단위 테스트가 있다.

### 문제와 개선점

1. `KafkaTemplate.send()`가 반환하는 future를 기다리지 않아 broker 전송 실패가 reactive 결과에 연결되지 않는다.
2. 모든 오류를 경고 로그 후 `Mono.empty()`로 바꿔 호출자는 성공으로 인식한다. 실패 정책과 재시도·DLQ 전략을 명시해야 한다.
3. 이벤트 envelope에 aggregate ID, event ID, schema version, correlation ID가 없다. 현재 payload는 단순 문자열이라 소비자 확장이 어렵다.
4. 모듈이 `application`을 `api`로 의존하지만 실제 구현은 domain의 `DomainEvent`, `EventPublisher`만 사용한다. domain 직접 의존으로 경계를 좁힐 수 있다.
5. `spring-boot-starter-webflux`는 현재 코드에 불필요해 보인다. 필요한 Reactor/Jackson/Kafka 의존성만 유지하는 편이 명확하다.

## 7. `check-mate-adapter-kafka-consumer`

### 책임

- domain-event topic 구독
- JSON을 파싱해 이벤트 type을 확인하고 현재는 로그만 기록

### 좋은 점

- 별도 실행 앱으로 분리할 수 있는 얇은 consumer Adapter다.
- topic과 consumer group을 설정으로 변경할 수 있다.

### 문제와 개선점

1. 현재 실질적인 비즈니스 처리가 없어 기능적으로는 로그 consumer다.
2. 예외를 잡고 반환하므로 손상된 메시지도 성공 처리되어 offset이 커밋될 수 있다. 재시도와 DLT 정책이 필요하다.
3. 문자열 JSON을 직접 파싱하며 producer와 공유하는 버전 있는 이벤트 계약이 없다.
4. 중복 수신에 대비한 idempotency 수단이 없다.
5. 테스트가 없다. 정상 메시지, 알 수 없는 type, 잘못된 JSON, handler 실패를 검증해야 한다.
6. domain 모듈에 의존하지만 실제 코드에서는 domain 타입을 사용하지 않는다. 공용 event-contract 모듈이 생기기 전까지는 이 의존성을 제거할 수 있다.

## 8. `check-mate-batch`

### 책임

- Spring Batch 인프라 활성화
- 종료 시각이 지난 미완료 일정을 완료 처리하는 Job/Step 구성

### 좋은 점

- Batch 정의와 실행 스케줄러를 별도 모듈로 나눴다.
- Job 구성 테스트가 있다.

### 문제와 개선점

1. Tasklet 안에서 reactive 파이프라인을 `.block()`한다. Spring Batch의 blocking 모델과 R2DBC를 섞은 선택이므로 thread/transaction 경계를 명시적으로 검증해야 한다.
2. JDBC 기반 Batch metadata transaction과 R2DBC 업무 데이터 변경은 하나의 트랜잭션이 아니다. 중간 실패 시 부분 완료될 수 있다.
3. 한 Step에서 최대 10,000건을 처리해 재시작 지점과 chunk 단위 복구가 없다.
4. 업무 서비스는 `endAt`이 아닌 Repository의 `startAt` 범위 쿼리에 기대고 있어 “만료” 의미와 실제 조회가 다를 수 있다.
5. 대량 처리라면 전용 SQL update, chunk-oriented step, 또는 단순 scheduled reactive job 중 하나로 목적에 맞게 단순화할 필요가 있다.

## 9. `check-mate-app`

### 책임

- Web, Persistence, Kafka Producer, Batch 모듈 조립
- API 서버 실행
- MariaDB R2DBC/JDBC, Kafka, Batch, scheduling 설정
- 매시간 만료 일정 Job 실행

### 좋은 점

- 실행 모듈이 내부 모듈을 조립하는 composition root 역할을 한다.
- API 서버와 consumer를 독립 프로세스로 배포할 수 있다.
- WebFlux 업무 접근과 Batch metadata용 JDBC를 설정에서 구분했다.

### 문제와 개선점

1. DB 사용자명과 비밀번호가 `root/root`로 저장소에 고정돼 있다. 환경변수와 profile별 설정으로 옮겨야 한다.
2. `schema.sql`은 README에서 수동 실행을 요구한다. Flyway/Liquibase로 버전 관리하는 편이 재현 가능하다.
3. Kafka나 MariaDB가 없으면 전체 API 앱 시작/기능이 강하게 영향을 받는다. local/test profile과 선택적 adapter 구성이 필요하다.
4. 스케줄러는 예외 메시지만 남겨 stack trace와 운영 관측성이 부족하다.
5. Actuator health, metrics, readiness/liveness 설정이 없다.
6. 전체 애플리케이션 context 및 API→DB 통합 테스트가 없다.

## 10. `check-mate-event-consumer-app`

### 책임

- Kafka Consumer Adapter만 조립해 별도 프로세스로 실행
- consumer group과 bootstrap server 설정

### 좋은 점

- API 트래픽과 이벤트 처리를 독립 확장·배포할 수 있다.
- 실행 진입점과 설정이 작고 명확하다.

### 문제와 개선점

1. serializer/deserializer, acknowledgement, retry, DLT 설정이 기본값에 의존한다.
2. 보안(SASL/SSL), 관측성, graceful shutdown 관련 운영 설정이 없다.
3. 현재 consumer가 로그만 남기므로 별도 서비스 운영 비용에 비해 제공 가치가 없다. 알림이나 통계 같은 첫 handler를 정한 뒤 활성화하는 편이 좋다.
4. smoke/context test와 Kafka 통합 테스트가 없다.

## 11. 모듈 경계 종합 평가

현재 의존 방향은 대체로 안쪽을 향해 헥사고날 구조의 형태가 잘 잡혀 있다. 다만 Application DTO를 Web이 그대로 사용하고, Reactor가 Domain Port까지 침투하며, Kafka producer가 Application을 넓게 노출하는 등 일부 경계는 실용적으로 타협되어 있다. 현 단계에서는 모듈을 더 쪼개기보다 컴파일 가능 상태, 오류 계약, 데이터 일관성, 통합 테스트를 먼저 확보하는 것이 효과적이다.

특히 persistence adapter는 domain Port 구현체이지만 `check-mate-app`이 application을 직접 의존하지 않고 adapter들의 `api` 전이 의존성으로 끌어온다. 실행 모듈이 사용하는 핵심 모듈을 직접 선언하면 의존 관계가 더 읽기 쉽고 전이 의존성 변경에도 안전하다.

## 12. 권장 작업 순서

### P0 — 실행 가능한 기준선 확보

1. `RepeatType` 타입 불일치를 수정하고 전체 컴파일·테스트를 통과시킨다.
2. Mac Command Line Tools 또는 사용 가능한 JDK/Gradle 실행 환경을 복구한다.
3. local/test profile을 만들고 MariaDB·Kafka 의존성이 없는 테스트 기준선을 만든다.

### P1 — FE 연동 가능한 API 품질

1. 입력 검증과 공통 오류 응답, 404 처리를 추가한다.
2. Checklist API 통합 테스트를 먼저 만들고 FE와 연결한다.
3. 운영 CORS origin과 환경변수 기반 설정을 적용한다.
4. OpenAPI 문서를 추가해 FE/BE 계약을 고정한다.

### P2 — 데이터 및 이벤트 신뢰성

1. DB migration과 index/foreign key를 도입한다.
2. 만료 일정 전용 쿼리와 batch 처리 전략을 정리한다.
3. 이벤트가 필수라면 Outbox, event envelope, retry/DLT, idempotency를 구현한다.
4. 이벤트가 아직 불필요하다면 Kafka 모듈을 optional profile로 내려 개발 복잡도를 줄인다.

### P3 — 운영 준비

1. 인증·인가와 사용자별 데이터 소유권을 추가한다.
2. Actuator, metrics, structured logging을 도입한다.
3. Testcontainers 기반 MariaDB/Kafka 통합 테스트와 CI를 구성한다.

## 13. 바로 시작하기 좋은 첫 작업

첫 작업은 **`RepeatType` 컴파일 오류 수정 + 전체 테스트 기준선 확보**가 적합하다. 이 상태를 통과시킨 뒤 **Checklist API의 validation/404/통합 테스트**를 묶어 FE 연동의 안정적인 첫 단위로 삼는 것이 좋다.

현재 로컬에서는 Git을 포함한 Apple 개발 도구 경로가 깨져 있어 실제 빌드와 Git 상태 검증을 수행하지 못했다. 따라서 이 문서의 문제점은 정적 분석 결과이며, P0 작업에서 실행 검증으로 확정해야 한다.
