# `check-mate-batch` 분석

## 역할과 경계

Spring Batch를 활성화하고 종료 시각이 지난 미완료 일정을 완료 상태로 바꾸는 Job과 Step을 정의한다. `check-mate-application`에 의존한다.

## 주요 흐름

```text
ScheduledJobLauncher
  → completeExpiredSchedulesJob
  → Tasklet
  → ScheduleBatchService
  → ScheduleRepository
```

Tasklet은 reactive 서비스 결과를 `.block()`해 Spring Batch의 동기 Step으로 연결한다.

## 평가

Job 정의와 실행 스케줄러가 분리되어 있고 Job 구성 테스트가 존재한다. 그러나 JDBC Batch metadata와 R2DBC 업무 데이터가 서로 다른 트랜잭션 경계를 가지며 대량 처리 전략도 아직 제한적이다.

## 확인된 문제

1. Tasklet에서 reactive pipeline을 block한다.
2. Batch JDBC transaction과 R2DBC 변경이 하나의 transaction이 아니다.
3. 최대 10,000건을 한 Step에서 처리해 chunk 재시작 지점이 없다.
4. 실제 조회는 `startAt` 범위에 기반해 `endAt` 기준 만료 의미와 다를 수 있다.
5. 처리 도중 실패하면 일부 일정만 완료된 상태로 남을 수 있다.

## 권장 작업

- P0: “만료”를 `endAt < now && !completed`로 명확히 정의한다.
- P1: 전용 조회 또는 조건 update를 구현한다.
- P2: 데이터 규모에 따라 bulk update, chunk Step, 단순 scheduled reactive job 중 하나를 선택한다.
- P2: 부분 실패와 재실행의 idempotency를 통합 테스트한다.
