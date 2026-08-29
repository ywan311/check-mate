# `check-mate-event-consumer-app` 분석

## 역할과 경계

Kafka Consumer Adapter를 독립 프로세스로 실행하는 Spring Boot 조립 모듈이다. API 서버와 이벤트 소비 workload를 분리한다.

## 조립 구조

```text
check-mate-event-consumer-app
  → check-mate-adapter-kafka-consumer
  → Spring Kafka
  → Kafka broker
```

애플리케이션 이름이 기본 consumer group에 사용되며 offset reset은 `earliest`로 설정돼 있다.

## 평가

API 트래픽과 이벤트 처리를 독립적으로 확장하고 배포할 수 있다는 장점이 있다. 그러나 현재 consumer가 로그만 남겨 별도 프로세스의 운영 비용에 비해 실질 가치가 작다.

## 확인된 문제

1. serializer/deserializer, acknowledgement, retry, DLT가 기본값에 의존한다.
2. SASL/SSL 등 Kafka 보안 설정이 없다.
3. health, metrics, lag 관측과 graceful shutdown 설정이 없다.
4. 실제 handler가 없어 이벤트를 소비해도 상태 변화가 없다.
5. context smoke test와 Kafka 통합 테스트가 없다.

## 권장 작업

- P1: 알림 또는 통계처럼 첫 consumer 기능을 정한 뒤 실행 앱을 활성화한다.
- P1: retry/DLT와 수동·레코드 ack 정책을 명시한다.
- P2: Actuator와 consumer lag metric을 구성한다.
- P2: 배포 환경의 Kafka 인증·암호화 설정을 profile로 분리한다.
- P2: Embedded Kafka 또는 Testcontainers smoke test를 추가한다.
