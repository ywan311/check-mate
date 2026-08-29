# `check-mate-app` 분석

## 역할과 경계

Web, Persistence, Kafka Producer, Batch를 조립하는 API 실행 모듈이다. Spring Boot 진입점, MariaDB와 Kafka 설정, schema, Batch scheduler를 보유한다.

## 조립 구조

```text
check-mate-app
├─ adapter-web
├─ adapter-persistence
├─ adapter-kafka-producer
└─ batch
```

R2DBC는 업무 데이터 접근에, JDBC는 Spring Batch metadata에 사용된다. 매시간 `completeExpiredSchedulesJob`을 실행한다.

## 평가

실행 가능한 composition root가 별도로 있어 핵심 모듈과 배포 설정을 구분했다. API와 consumer도 서로 독립 배포할 수 있다. 하지만 개발 인프라 의존성이 강하고 시크릿 및 DB schema 관리가 운영 수준에 미치지 못한다.

## 확인된 문제

1. DB 계정 `root/root`가 설정 파일에 고정돼 있다.
2. 업무 schema는 수동 실행을 전제로 하며 migration 이력이 없다.
3. MariaDB와 Kafka가 없을 때 local 개발과 context test가 어렵다.
4. 스케줄 실패 시 메시지만 기록해 stack trace와 metric이 부족하다.
5. Actuator health, readiness/liveness, metrics가 없다.
6. 전체 context 및 API→DB 통합 테스트가 없다.
7. 핵심 application 의존성을 adapter의 전이 의존성으로 얻는다.

## 권장 작업

- P0: local/test profile과 환경변수 기반 설정을 만든다.
- P1: application 모듈을 직접 의존성으로 명시한다.
- P1: Flyway/Liquibase로 schema를 버전 관리한다.
- P2: Actuator와 관측성 설정을 추가한다.
- P2: Testcontainers 기반 context/API 통합 테스트를 구성한다.
