# ---------- Etapa 1: compilar ----------
FROM gradle:8.10.2-jdk21 AS build
WORKDIR /app
COPY build.gradle settings.gradle ./
RUN gradle dependencies --no-daemon -q > /dev/null 2>&1 || true
COPY src ./src
RUN gradle bootJar --no-daemon -x test -q

# ---------- Etapa 2: imagen liviana para ejecutar ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S crediya && adduser -S crediya -G crediya
COPY --from=build /app/build/libs/*.jar app.jar
USER crediya
EXPOSE 8080
ENV SERVER_PORT=8080
HEALTHCHECK --interval=15s --timeout=5s --start-period=40s --retries=5 \
  CMD wget -qO- http://localhost:8080/actuator/health | grep -q UP || exit 1
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
