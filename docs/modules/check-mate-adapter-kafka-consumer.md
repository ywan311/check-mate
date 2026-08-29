# `check-mate-adapter-kafka-consumer` 분석

## 역할과 경계

Kafka domain-event topic을 구독하는 입력 Adapter다. 현재는 JSON을 파싱해 type과 원문을 로그로 남기며 후속 업무 처리는 없다.

## 주요 흐름

```text
Kafka topic → @KafkaListener → JSON parse → type 확인 → log
```

설정값으로 topic과 consumer group을 바꿀 수 있다.

## 평가

별도 실행 앱으로 분리 가능한 작은 Adapter라는 점은 좋다. 다만 현재는 로그 consumer이고, 실패·중복·계약 버전에 대한 운영 정책이 없다.

## 확인된 문제

1. 알림이나 통계 등 실제 이벤트 handler가 없다.
2. parse 또는 처리 예외를 catch한 후 반환해 실패 메시지가 성공 처리될 수 있다.
3. retry와 Dead Letter Topic 설정이 없다.
4. producer와 공유하는 버전 있는 이벤트 계약이 없다.
5. 중복 메시지에 대한 idempotency가 없다.
6. 정상·비정상 메시지를 다루는 테스트가 없다.
7. 코드에서 domain 타입을 사용하지 않아 domain 의존성이 불필요해 보인다.

## 권장 작업

- P1: 첫 실제 handler의 목적과 side effect를 정의한다.
- P1: 잘못된 JSON과 처리 실패에 대한 retry/DLT 정책을 구성한다.
- P2: event contract와 handler registry를 도입한다.
- P2: event ID 기반 중복 처리 방지를 구현한다.
- P2: Embedded Kafka 또는 Testcontainers 통합 테스트를 추가한다.
