# `check-mate-adapter-kafka-producer` 분석

## 역할과 경계

Domain의 `EventPublisher` Port를 Kafka로 구현하는 출력 Adapter다. 이벤트를 JSON envelope로 직렬화해 설정된 topic으로 보낸다.

## 주요 흐름

```text
ApplicationService
  → EventPublisher
  → KafkaEventPublisher
  → KafkaTemplate
  → check-mate-domain-events topic
```

현재 envelope는 `type`, `occurredAt`, `payload` 세 필드이며 Kafka key로 이벤트 type을 사용한다.

## 평가

Kafka 세부 구현과 topic 설정이 핵심 계층에서 분리되어 있고 단위 테스트가 있다. 그러나 전송 완료를 기다리지 않고 오류를 삼켜 이벤트 유실을 호출자가 알 수 없다.

## 확인된 문제

1. `KafkaTemplate.send()`의 future를 reactive 완료 신호에 연결하지 않는다.
2. 직렬화·전송 오류를 `Mono.empty()`로 바꿔 업무 요청은 성공으로 끝난다.
3. event ID, aggregate ID, schema version, correlation ID가 없다.
4. payload가 단순 문자열이라 소비자가 안정적으로 확장하기 어렵다.
5. 실제 사용은 domain 타입뿐인데 application을 `api`로 넓게 의존한다.
6. WebFlux starter가 현재 구현에 과한 의존성일 수 있다.

## 권장 작업

- P1: 전송 future를 `Mono`에 연결하고 실패 정책을 명확히 한다.
- P2: Outbox 또는 명시적 best-effort 정책 중 하나를 선택한다.
- P2: 버전 있는 event envelope와 typed payload를 정의한다.
- P2: retry, timeout, metric을 추가한다.
- P3: 프로젝트 의존성을 domain으로 축소하고 불필요한 starter를 제거한다.
