# ---------- Etapa 1: compilacion ----------
FROM maven:3.8.8-eclipse-temurin-11 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

# ---------- Etapa 2: ejecucion ----------
FROM eclipse-temurin:11-jre
WORKDIR /app
RUN useradd --system --no-create-home appuser
COPY --from=build /app/target/prueba-tecnica-*.jar app.jar
USER appuser
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=70", "-XX:+UseSerialGC", "-jar", "/app/app.jar"]
