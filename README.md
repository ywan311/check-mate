# Check Mate BE

일정·체크리스트 관리를 위한 백엔드 (Multi-module, Hexagonal Architecture, Batch, Kafka).

## 구조

- **check-mate-domain**: 도메인 엔티티, Port 인터페이스 (Repository, EventPublisher)
- **check-mate-application**: 유스케이스, DTO, Application Service
- **check-mate-adapter-persistence**: R2DBC 기반 Schedule/Checklist 저장소 구현
- **check-mate-adapter-web**: REST API (Schedule, Checklist CRUD)
- **check-mate-adapter-kafka-producer**: 도메인 이벤트 Kafka 발행
- **check-mate-adapter-kafka-consumer**: Kafka 도메인 이벤트 구독
- **check-mate-batch**: Spring Batch (만료 일정 완료 처리 등)
- **check-mate-app**: API 서버 실행 모듈 (Web + Persistence + Kafka Producer + Batch)
- **check-mate-event-consumer-app**: 이벤트 컨슈머 실행 모듈

## 사전 요구사항

- Java 21
- MariaDB (로컬 3306, DB명 `check-mate`)
- Kafka (로컬 9092, 토픽 `check-mate-domain-events`)

## DB 스키마

`check-mate-app/src/main/resources/schema.sql` 내용을 DB에 실행한 뒤 서버를 띄우세요.

## 실행

```bash
# API 서버 (포트 8080)
./gradlew :check-mate-app:bootRun

# 이벤트 컨슈머 (별도 프로세스)
./gradlew :check-mate-event-consumer-app:bootRun
```

## API 요약

| 메서드 | 경로 | 설명 |
|--------|------|------|
| GET | /api/schedules | 일정 목록 (from, to, page, size) |
| GET | /api/schedules/{id} | 일정 상세 |
| POST | /api/schedules | 일정 생성 |
| PUT | /api/schedules/{id} | 일정 수정 |
| PATCH | /api/schedules/{id}/complete | 완료 토글 |
| DELETE | /api/schedules/{id} | 일정 삭제 |
| GET | /api/checklists | 체크리스트 목록 |
| GET | /api/checklists/{id} | 체크리스트 상세 |
| POST | /api/checklists | 체크리스트 추가 |
| PUT | /api/checklists/{id} | 체크리스트 수정 |
| PATCH | /api/checklists/{id}/toggle | 체크 토글 |
| DELETE | /api/checklists/{id} | 체크리스트 삭제 |

## 빌드

```bash
./gradlew clean build
```

## 협업 규칙

- 브랜치 생성, 커밋, Pull Request와 병합 방식은 [Git Flow 규칙](docs/GIT_FLOW.md)을 따른다.
- 모든 변경은 `./gradlew clean test build --no-daemon`을 통과해야 한다.

## 기술 스택

- Java 21, Spring Boot 3.3.5
- Spring WebFlux, R2DBC (MariaDB)
- Spring Batch, Spring Kafka
