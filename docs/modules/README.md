# Check Mate 모듈별 분석

각 문서는 해당 모듈만 독립적으로 이해할 수 있도록 책임, 의존성, 주요 흐름, 장점, 위험 요소와 권장 작업을 정리한다.

| 모듈 | 분석 문서 | 한 줄 책임 |
|---|---|---|
| `check-mate-domain` | [domain](./check-mate-domain.md) | 핵심 모델과 Port |
| `check-mate-application` | [application](./check-mate-application.md) | 유스케이스와 DTO |
| `check-mate-adapter-web` | [web](./check-mate-adapter-web.md) | REST 입력 Adapter |
| `check-mate-adapter-persistence` | [persistence](./check-mate-adapter-persistence.md) | R2DBC 출력 Adapter |
| `check-mate-adapter-kafka-producer` | [kafka producer](./check-mate-adapter-kafka-producer.md) | 이벤트 발행 Adapter |
| `check-mate-adapter-kafka-consumer` | [kafka consumer](./check-mate-adapter-kafka-consumer.md) | 이벤트 소비 Adapter |
| `check-mate-batch` | [batch](./check-mate-batch.md) | 만료 일정 처리 Job |
| `check-mate-app` | [app](./check-mate-app.md) | API/Batch 실행 조립체 |
| `check-mate-event-consumer-app` | [consumer app](./check-mate-event-consumer-app.md) | Consumer 실행 조립체 |

전체 구조와 우선순위는 상위 문서 [MODULE_ANALYSIS](../MODULE_ANALYSIS.md)를 참고한다.
