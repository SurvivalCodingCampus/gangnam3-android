# 트러블 슈팅

---

## 1. Koin `singleOf`로 바꾼 뒤 Start Cooking 누르면 앱이 튕김

- **작성일**: 2026-12-03
- **문제**: 스플래시에서 `Start Cooking`을 누르면 로그인 화면으로 넘어가지 못하고 앱이 종료됨.

```
InstanceCreationException: Could not create instance for '[Singleton: 'AuthRepositoryImpl' ...]'
  Caused by: InstanceCreationException: Could not create instance for '[Singleton: 'FakeAuthDataSource' ...]'
    Caused by: NoDefinitionFoundException: No definition found for type 'java.lang.String'.
```

- **원인**
  - Koin 모듈을 `singleOf(::FakeAuthDataSource)`로 바꾼 게 원인.
  - `singleOf(::Class)`는 **생성자 기본값을 무시**하고, 모든 파라미터를 `get()`으로 Koin에서 찾으려고 함.
  - Fake 데이터소스 생성자는 `statusCode: StatusCode = StatusCode.Ok`, `authJson: String = "..."`처럼 **기본값 있는 파라미터만** 가지고 있음 → Koin에 등록 안 된 `String`, `StatusCode`를 찾다가 크래시.
  - 로그인 화면 진입 시 `SignInScreenViewModel → AuthRepository → AuthDataSource` 순서로 처음 생성되기 때문에 Start Cooking 시점에 터짐. (나머지 Fake 데이터소스 5개도 같은 상태였음)

- **해결**: 기본값을 써야 하는 Fake 데이터소스는 람다로 직접 생성.

```kotlin
// Before
singleOf(::FakeAuthDataSource) bind AuthDataSource::class

// After
single<AuthDataSource> { FakeAuthDataSource() }
```

- Repository처럼 생성자 파라미터가 전부 Koin에 등록된 타입이면 `singleOf` 그대로 사용해도 됨.

- **배운 점**
  - `singleOf` / `factoryOf` / `viewModelOf`는 "생성자 파라미터 전부를 Koin이 채워줄 수 있을 때"만 쓸 수 있음.
  - DI 설정 오류는 컴파일 타임에 안 잡히고 **해당 객체가 처음 생성되는 시점**에 런타임 크래시로 나타남 → 모듈 바꾼 뒤엔 화면을 직접 다 눌러봐야 함.
  - 크래시 로그는 `adb logcat -b crash`로 맨 아래 `Caused by`부터 보면 원인을 빨리 찾을 수 있음.

---

## 2. product flavor 이름을 `test`로 만들 수 없음

- **작성일**: 2026-12-03
- **문제**: 빌드 변형을 `dev` / `test` / `prod`로 만들려고 `create("test")`를 추가하니 Gradle 설정 단계에서 실패.

```
ProductFlavor names cannot start with 'test'
```

- **원인**: Android Gradle Plugin은 flavor 이름을 **소스셋 폴더와 Task 이름**에 그대로 씀. `test`는 이미 유닛 테스트가 쓰는 이름이라 충돌함.
  - **소스셋**: flavor `test`의 소스 폴더 `src/test/` = 이미 유닛 테스트 폴더
  - **변형별 테스트 소스셋**: `src/testDebug/`, `src/testDevDebug/` 같은 `test` + 변형 이름 폴더는 "그 변형의 유닛 테스트"라는 뜻이라 구분 불가
  - **Task**: `testDevDebugUnitTest`처럼 유닛 테스트 Task가 `test`로 시작 → 이름이 겹쳐 모호해짐
  - 그래서 `test`뿐 아니라 `testServer`, `testing` 등 **`test`로 시작하는 이름은 전부 금지**.

- **해결**: 테스트 서버용 flavor 이름을 `staging`으로 변경. 사용자에게 보이는 표기만 `test`로 맞춤.

```kotlin
create("staging") {
    dimension = "environment"
    applicationIdSuffix = ".test"
    versionNameSuffix = "-test"
    resValue("string", "app_name", "RecipeApp (test)")
    buildConfigField("String", "FLAVOR_LABEL", "\"test\"")
}
```

| flavor | 앱 이름 | 버전명 | Search 화면 제목 |
|---|---|---|---|
| `dev` | RecipeApp (dev) | 1.0-dev | Search recipes (dev) |
| `staging` | RecipeApp (test) | 1.0-test | Search recipes (test) |
| `prod` | RecipeApp | 1.0 | Search recipes |

- **같이 만난 에러**: `resValue`를 쓰려면 `buildFeatures`에서 켜야 함 (`BuildConfig`도 마찬가지).

```
Product Flavor dev contains custom resource values, but the feature is disabled.
```

```kotlin
buildFeatures {
    compose = true
    buildConfig = true // BuildConfig.FLAVOR_LABEL 사용
    resValues = true   // resValue("string", "app_name", ...) 사용
}
```

- **배운 점**
  - flavor 이름은 내부 식별자일 뿐이고, 사용자에게 보이는 값(앱 이름, 버전명, 화면 표기)은 `resValue` / `versionNameSuffix` / `buildConfigField`로 따로 정할 수 있음.
  - 배포 전 검증 환경은 보통 `staging`(또는 `qa`, `stage`)이라고 부름.
  - flavor를 추가하면 Task 이름이 바뀜: `testDebugUnitTest` → `testDevDebugUnitTest`, `installDebug` → `installDevDebug`.
