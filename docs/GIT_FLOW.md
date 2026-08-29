# Check Mate Git Flow 규칙

## 1. 장기 브랜치

| 브랜치 | 목적 | 직접 push |
|---|---|---|
| `master` | 운영 배포 가능한 안정 버전 | 금지 |
| `develop` | 다음 릴리스를 통합하는 기준 브랜치 | 금지 |

`master`와 `develop`은 보호 브랜치로 운영한다. 모든 변경은 Pull Request와 필수 CI를 통과한 뒤 병합한다.

## 2. 작업 브랜치

| 종류 | 시작점 | 병합 대상 | 이름 예시 |
|---|---|---|---|
| Feature | `develop` | `develop` | `feature/checklist-validation` |
| Release | `develop` | `master`, 이후 `develop` | `release/1.2.0` |
| Hotfix | `master` | `master`, 이후 `develop` | `hotfix/kafka-timeout` |

브랜치 이름은 소문자 영문, 숫자, 하이픈을 사용한다. 하나의 브랜치는 하나의 목적만 가진다.

## 3. Feature 작업 순서

```bash
git switch develop
git pull --ff-only origin develop
git switch -c feature/<short-description>

# 구현 및 검증
./gradlew clean test build --no-daemon

git add <files>
git commit -m "feat(scope): concise description"
git push -u origin feature/<short-description>
```

그다음 `feature/*`에서 `develop`으로 Pull Request를 만든다. Feature 브랜치를 로컬에서 `develop`에 직접 merge하지 않는다.

## 4. Release 작업 순서

1. `develop`에서 `release/<version>`을 생성한다.
2. 버전, 문서, 배포 설정과 release blocker만 수정한다.
3. 전체 테스트 후 `master` 대상 Pull Request를 병합한다.
4. 병합 커밋에 `v<version>` annotated tag를 만든다.
5. 같은 release 변경을 `develop`에도 병합한다.

```bash
git tag -a v1.2.0 -m "Release 1.2.0"
git push origin v1.2.0
```

## 5. Hotfix 작업 순서

1. `master`에서 `hotfix/<description>`을 생성한다.
2. 장애 수정과 회귀 테스트만 포함한다.
3. `master` 대상 Pull Request를 병합하고 patch version tag를 만든다.
4. 동일 변경을 `develop`에 반드시 반영한다.

## 6. Commit 규칙

Conventional Commits 형식을 사용한다.

```text
<type>(<scope>): <summary>
```

| Type | 용도 |
|---|---|
| `feat` | 사용자 기능 |
| `fix` | 결함 수정 |
| `refactor` | 동작을 바꾸지 않는 구조 개선 |
| `test` | 테스트 추가·수정 |
| `docs` | 문서 변경 |
| `build` | 빌드와 의존성 |
| `chore` | 기타 유지보수 |

- summary는 명령형으로 간결하게 작성한다.
- 관련 없는 변경을 한 커밋에 섞지 않는다.
- 빌드 산출물, 자격 증명, 로컬 환경 파일을 커밋하지 않는다.
- breaking change는 본문에 `BREAKING CHANGE:`를 기록한다.

## 7. Pull Request와 병합 규칙

- PR 제목도 Conventional Commits 형식을 따른다.
- 설명에 목적, 주요 변경, 테스트 결과, 운영 영향과 rollback 방법을 기록한다.
- `./gradlew clean test build --no-daemon` 성공을 필수 조건으로 한다.
- 최소 1명의 승인을 권장한다.
- 미해결 review comment가 있으면 병합하지 않는다.
- Feature PR은 **Squash and merge**를 기본으로 한다.
- Release와 Hotfix의 장기 브랜치 반영은 이력이 드러나도록 merge commit을 허용한다.
- 병합 후 작업 브랜치를 원격과 로컬에서 삭제한다.

## 8. 충돌과 동기화

Feature 브랜치가 오래 유지되면 최신 `develop`을 반영한다.

```bash
git fetch origin
git rebase origin/develop
./gradlew clean test build --no-daemon
git push --force-with-lease
```

공유 중인 브랜치에서는 rebase 전에 작업자와 합의한다. 강제 push가 필요하면 반드시 `--force-with-lease`를 사용하며 `master`와 `develop`에는 사용하지 않는다.

## 9. 최초 `develop` 생성

원격에 `develop`이 아직 없다면 프로젝트 관리자가 현재 안정적인 `master`에서 한 번만 생성한다.

```bash
git switch master
git pull --ff-only origin master
git switch -c develop
git push -u origin develop
```

생성 후 GitHub에서 `master`와 `develop`의 branch protection 및 필수 CI를 설정한다.
