# Check Mate 개선 진행 내역

> 작업일: 2026-08-29

## 완료

- Domain에 누락된 Reactor 공개 의존성 선언
- `RepeatType`을 독립 도메인 enum으로 통일해 모듈 간 타입 불일치 제거
- Java parameter metadata를 활성화해 WebFlux argument binding 복구
- Builder DTO에 Jackson 역직렬화 지원 추가
- 요청 제목·정렬 순서·반복 유형·일정 기간·pagination validation 추가
- RFC Problem Detail 기반 400/404 공통 오류 처리 추가
- 없는 리소스 조회·수정·토글·삭제에 명시적 Not Found 적용
- 삭제 전에 리소스 존재 여부 확인
- 일정 완료 시 `updatedAt` 갱신
- 만료 일정을 `endAt < before AND completed = false` 전용 Port로 조회
- R2DBC pagination을 `Pageable`로 DB 계층에 전달
- 일정·체크리스트 주요 조회 index 추가
- Kafka 발행 future를 기다리고 실패를 호출자에게 전파
- DB·Kafka·서버 설정을 환경변수로 덮어쓸 수 있도록 변경
- CORS origin 기본값을 localhost 계열로 제한하고 환경변수화
- 기존 WebFlux·Batch 테스트 설정 오류 복구
- validation 및 Kafka 실패 회귀 테스트 추가

## 환경변수

| 변수 | 기본값 |
|---|---|
| `DB_R2DBC_URL` | `r2dbc:mariadb://localhost:3306/check-mate` |
| `DB_JDBC_URL` | `jdbc:mariadb://localhost:3306/check-mate` |
| `DB_USERNAME` | `root` |
| `DB_PASSWORD` | `root` |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` |
| `SERVER_PORT` | `8080` |
| `ALLOWED_ORIGIN_PATTERNS` | localhost와 127.0.0.1의 모든 포트 |

운영 환경에서는 모든 DB 기본값을 명시적으로 덮어써야 한다.

## 남은 설계 과제

다음 항목은 단순 수정이 아니라 인프라·제품 정책 결정이 필요해 이번 변경에 포함하지 않았다.

- Transactional Outbox와 이벤트 재발행 worker
- Kafka retry/DLT 및 consumer idempotency
- Flyway/Liquibase migration 전환
- 인증·인가와 사용자별 데이터 소유권
- Actuator, metric, tracing과 운영 dashboard
- Testcontainers 기반 MariaDB/Kafka 통합 테스트
- Spring Batch와 R2DBC의 transaction 모델 단순화
