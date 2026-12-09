# RecipeApp

안드로이드 수업 과제용 레시피 앱. Kotlin + Jetpack Compose, 단일 `app` 모듈.

## 빌드 / 테스트

```bash
./gradlew testDevDebugUnitTest      # 단위 테스트 (JUnit5 + AssertJ + coroutines-test)
./gradlew test                      # 전체 flavor 단위 테스트
./gradlew assembleDevDebug          # dev 빌드
./gradlew connectedStagingDebugAndroidTest   # 기기 테스트
```

- Product flavor: `dev`(Mock) / `staging`(테스트 서버, suffix `.test`) / `prod`(실서버)
- flavor별 DI 차이는 `app/src/{dev,staging,prod}/.../core/di/` (`NetworkModule`, `BookmarkModule`)
- 앱 링크 도메인은 `gradle.properties`의 `appLinkHost` → manifest placeholder

## 스택

- UI: Compose, Material3, Coil3
- 내비게이션: Navigation3 (`core/routing/Route.kt`, `NavigationRoot.kt`, `DeepLink.kt`)
- DI: Koin (`core/di/`)
- 로컬 DB: Room + KSP (북마크 offline-first)
- 백그라운드: WorkManager (`core/sync/BookmarkSyncWorker`)
- 직렬화: kotlinx.serialization

## 아키텍처

기능(feature)별 패키지 → 레이어 분리: `auth/`, `recipe/`, `profile/`, 공통은 `core/`.

```
<feature>/
  data/        datasources(인터페이스 + Fake*), models(*Dto), mappers, repositories(*Impl), local(Room)
  domain/      entities, repositories(인터페이스), usecases(*UseCase, operator invoke)
  presentation/<screen>/
               *Screen.kt (Root + Screen), *ScreenViewModel.kt, *State/*UiState, *Action, *Event
```

### Presentation 규칙 (MVI)

- ViewModel: `StateFlow<State>` + `SharedFlow<Event>`, 입력은 `fun onAction(action: XxxAction)` 하나로 받음
- 화면 이동·스낵바 같은 일회성 동작은 Event로 emit
- `XxxScreenRoot`: ViewModel 주입, state 수집, Event를 `LaunchedEffect`로 처리, 판단·변환 로직 담당
- `XxxScreen`: state + `onAction`만 받는 stateless Composable (Preview 가능하게 유지)
- 네트워크 결과는 `core/network/Result`, `SafeCall` 사용

## 테스트

- 위치: `app/src/test/java/...` (main과 같은 패키지 구조)
- JUnit5 (`@Test` from `org.junit.jupiter.api`), AssertJ `assertThat`
- 의존성은 Fake로 대체 (`FakeBookmarkRepository`, `FakeConnectivityObserver`, `Fake*DataSource`)
- ViewModel 테스트는 `kotlinx-coroutines-test` (`runTest`, `Dispatchers.setMain`)

## 컨벤션

- 커밋 메시지: `feat:` / `refactor:` / `fix:` / `docs:` / `chore:` + 한국어 설명
- 코드 주석은 한국어, 짧게 "왜"를 설명
- TIL은 `docs/TIL/YYYY-MM-DD.md`
- PR은 `master`가 아닌 본인 브랜치(`student/NN_이름`)로, 제목 `[YYYY-MM-DD] 이름 - 과제 제출` (`.github/pull_request_template.md` 참고)
