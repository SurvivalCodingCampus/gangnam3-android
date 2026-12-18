# syntax=docker/dockerfile:1

# 1단계: 호스트 소스를 복사해 jar를 빌드한다. (테스트는 호스트에서 ./gradlew test 로 돌린다)
FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle gradle
COPY src src
RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew bootJar -x test --no-daemon \
    && find build/libs -name '*.jar' ! -name '*-plain.jar' -exec cp {} app.jar \;

# 2단계: 실행에 필요한 JRE와 jar만 담은 작은 이미지.
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=build /workspace/app.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
