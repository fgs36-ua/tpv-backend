# -- ETAPA 1: Construcción (Usa tu PC) --
FROM --platform=$BUILDPLATFORM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

# -- ETAPA 2: Ejecución (Java 17 sí soporta tu NAS ARM v7) --
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Copiamos el JAR generado
COPY --from=build /app/target/backend-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-Djava.net.preferIPv4Stack=true", "-jar", "app.jar"]