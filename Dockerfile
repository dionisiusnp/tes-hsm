# ---------------------------------------------------------------------------
# Stage 1 — build dengan Maven
# ---------------------------------------------------------------------------
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /build

# Pre-fetch dependency agar tersimpan di layer terpisah dan tidak diunduh ulang
# setiap kali source berubah. Kegagalan diabaikan karena ini hanya cache warm-up:
# goal `package` di bawah tetap akan mengunduh apa pun yang kurang.
COPY pom.xml .
RUN mvn -B -DskipTests dependency:go-offline || true

COPY src ./src
RUN mvn -B -DskipTests clean package && \
    mv target/*.jar /build/app.jar

# ---------------------------------------------------------------------------
# Stage 2 — runtime JRE saja
# ---------------------------------------------------------------------------
FROM eclipse-temurin:21-jre-alpine AS runtime

RUN addgroup -S spring && adduser -S spring -G spring

WORKDIR /app
COPY --from=build /build/app.jar /app/app.jar
RUN chown -R spring:spring /app

USER spring

ENV SERVER_PORT=8055 \
    JAVA_OPTS="-XX:MaxRAMPercentage=75"

EXPOSE 8055

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
