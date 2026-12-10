# RecipeApp

안드로이드 수업 과제용 레시피 앱. Kotlin + Jetpack Compose, 단일 `app` 모듈.

## 빌드 / 테스트

```bash
./gradlew testDevDebugUnitTest      # 단위 테스트 (JUnit5 + AssertK + Turbine + coroutines-test)
./gradlew test                      # 전체 flavor 단위 테스트
./gradlew assembleDevDebug          # dev 빌드
./gradlew connectedStagingDebugAndroidTest   # 기기 테스트
```

- Product flavor: `dev`(Mock) / `staging`(테스트 서버, suffix `.test`) / `prod`(실서버)
- flavor별 DI 차이는 `app/src/{dev,staging,prod}/.../core/di/` (`NetworkModule`, `BookmarkModule`)
- 앱 링크 도메인은 `gradle.properties`의 `appLinkHost` → manifest placeholder

## 스택

- UI: Compose, Material3, Coil3
- 내비게이션: Navigation3 (화면 키는 `<feature>/presentation/navigation/*NavKeys.kt`의 `*Key`, 조립은 `core/routing/NavigationRoot.kt`, `DeepLink.kt`)
- DI: Koin. 기능·레이어별 모듈(`<feature>/di/`: `recipeDataModule`, `recipePresentationModule` …, `core/di/CoreDataModule.kt`), 등록은 `RecipeApplication`에서만
- 로컬 DB: Room + KSP (북마크 offline-first)
- 백그라운드: WorkManager (`core/sync/BookmarkSyncWorker`, Koin `workerOf`로 생성자 주입)
- 직렬화: kotlinx.serialization

## 아키텍처

기능(feature)별 패키지 → 레이어 분리: `auth/`, `recipe/`, `profile/`, 공통은 `core/`.
`.claude/skills/android-*` 스킬 규칙을 따름 (멀티모듈 분리는 아직 안 함).

```
<feature>/
  data/        datasources(인터페이스 + Fake*), models(*Dto), mappers, repositories, local(Room)
  domain/      entities, repositories(인터페이스), usecases(*UseCase, execute())
  di/          Koin 모듈 (domain을 순수 Kotlin으로 두려고 따로 분리)
  presentation/<screen>/
               *State, *Action, *Event, *ViewModel, *Root.kt, *Screen.kt
```

- Repository 구현체는 `Impl` 대신 역할이 드러나는 이름 (`RemoteRecipeRepository`, `OfflineFirstBookmarkRepository`)
- UseCase는 `execute()` 사용, 단순 1:1 Repository 호출이면 ViewModel에서 Repository 직접 호출

### 오류 처리

- `core/domain/Result<D, E : Error>` + `DataError.Network/Local`, 확장 함수 `map` / `onSuccess` / `onFailure`
- 네트워크 예외·상태 코드 → `DataError.Network` 변환은 `core/network/SafeCall.kt`의 `safeCall` 한 곳에서
- 화면 문구는 `core/presentation/util/UiText` (문자열 리소스), 공용 오류는 `DataError.toUiText()

### Presentation 규칙 (MVI)

- ViewModel: `StateFlow<State>` + `SharedFlow<Event>`, 입력은 `fun onAction(action: XxxAction)` 하나로 받음
- 화면 이동·스낵바 같은 일회성 동작은 Event로 emit
- 판단·변환 로직(표시용 문자열, 탭 선택 등)은 ViewModel/State에 둠
- `XxxRoot` (별도 파일): `koinViewModel()` 주입, state 수집, Event를 `LaunchedEffect`로 처리, 스낵바·BottomSheet·스크롤 감지 등 UI 요소 상태
- `XxxScreen`: state + `onAction`만 받는 stateless Composable (Preview 가능하게 유지)
- 폼 입력처럼 프로세스 종료 후에도 필요한 값은 `SavedStateHandle` (`SignUpViewModel` 참고)

## 테스트

- 위치: `app/src/test/java/...` (main과 같은 패키지 구조)
- JUnit5 (`@Test` from `org.junit.jupiter.api`), AssertK `assertThat` (`assertk.assertions.*`)
- 의존성은 Fake로 대체 (`FakeBookmarkRepository`, `FakeConnectivityObserver`, `Fake*DataSource`)
- ViewModel 테스트는 `kotlinx-coroutines-test` (`runTest`) + `@RegisterExtension val mainDispatcherExtension = MainDispatcherExtension()` (`core/testing/`)
  - 기본은 `UnconfinedTestDispatcher`, 로딩 단계나 가상 시간(delay/debounce)을 직접 넘겨야 하면 `StandardTestDispatcher()`를 넘김
- 이벤트(SharedFlow)는 Turbine `events.test { awaitItem() }`로 검증

## 컨벤션

- 커밋 메시지: `feat:` / `refactor:` / `fix:` / `docs:` / `chore:` + 한국어 설명
- 코드 주석은 한국어, 짧게 "왜"를 설명
- TIL은 `docs/TIL/YYYY-MM-DD.md`
- PR은 `master`가 아닌 본인 브랜치(`student/NN_이름`)로, 제목 `[YYYY-MM-DD] 이름 - 과제 제출` (`.github/pull_request_template.md` 참고)
