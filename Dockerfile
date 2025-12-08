# -- ETAPA 1: Construcción --
# Usamos una imagen de Maven con Java 21
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

# -- ETAPA 2: Ejecución --
# Usamos la imagen ligera de Java 21
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Copiamos el JAR generado
COPY --from=build /app/target/backend-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]