# Build stage
FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /app

# Copy wrapper and configuration files
COPY gradle /app/gradle
COPY gradlew /app/gradlew
RUN chmod +x /app/gradlew
COPY settings.gradle /app/settings.gradle
COPY gradle.properties /app/gradle.properties
COPY app/build.gradle /app/app/build.gradle

# Warm up dependencies
RUN ./gradlew :app:dependencies --no-daemon || true

# Copy source code and build
COPY app/src /app/app/src
RUN ./gradlew :app:build -x test --no-daemon

# Run stage
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /app/app/build/libs/*.jar app.jar

# Hugging Face Spaces runs on port 7860 by default
ENV SERVER_PORT=7860
EXPOSE 7860

ENTRYPOINT ["java", "-jar", "app.jar"]
