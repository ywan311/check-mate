# `check-mate-adapter-web` 분석

## 역할과 경계

WebFlux 기반 REST 입력 Adapter다. HTTP 요청을 Application Service에 전달하고 reactive 응답을 반환한다. `check-mate-application`에 의존한다.

## API 범위

| 리소스 | 지원 동작 |
|---|---|
| `/api/schedules` | 목록, 상세, 생성, 수정, 완료 변경, 삭제 |
| `/api/checklists` | 목록, 상세, 생성, 수정, 토글, 삭제 |

`WebConfig`는 Expo 등 별도 origin에서 호출할 수 있도록 CORS filter를 제공한다.

## 주요 흐름

```text
HTTP request → Controller → ApplicationService → Mono/Flux → HTTP response
```

## 평가

Controller는 얇고 유스케이스 위임에 집중한다. 일정과 체크리스트 Controller 테스트도 존재한다. 하지만 외부 계약을 보호할 입력 검증과 공통 오류 응답이 없다.

## 확인된 문제

1. `@Valid`, `@NotBlank`, 날짜·pagination 범위 검증이 없다.
2. 전역 예외 처리기가 없어 400·404·409 응답 형식이 정의되지 않았다.
3. `PUT`이 null 필드를 유지하므로 실제 동작은 부분 변경에 가깝다.
4. `Instant` query 형식과 오류 응답이 문서화되지 않았다.
5. wildcard origin과 credentials를 함께 허용한다. 운영 설정으로는 범위가 넓다.
6. OpenAPI 계약이 없어 FE가 소스나 수기 문서에 의존해야 한다.

## 권장 작업

- P1: Web 전용 request 모델에 Bean Validation을 적용한다.
- P1: `ProblemDetail` 기반 공통 오류 응답과 404 매핑을 추가한다.
- P1: PUT/PATCH 의미를 확정하고 API 테스트로 고정한다.
- P1: profile별 CORS origin을 환경변수로 제한한다.
- P2: springdoc OpenAPI를 추가해 FE 계약을 자동화한다.
